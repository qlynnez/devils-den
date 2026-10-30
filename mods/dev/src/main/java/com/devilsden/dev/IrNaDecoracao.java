package com.devilsden.dev;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import com.devilsden.decoracao.Ambiente;
import com.devilsden.decoracao.BlocosDaDecoracao;
import com.devilsden.decoracao.Comodos;
import com.devilsden.decoracao.Interiores;
import com.devilsden.decoracao.Mobiliar;
import com.devilsden.decoracao.Mobilia;
import com.devilsden.decoracao.bloco.BlocoMovelDuplo;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Rodovias;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Os comandos da decoração (a 1ª leva, 15/10/2026; a 2ª no mesmo dia), debaixo de {@code /dd decoracao}:
 * <pre>
 * /dd decoracao ir AMBIENTE INDICE      a câmera DENTRO do cômodo mais mobiliado do ambiente, no prédio INDICE (o mais perto é o 0)
 * /dd decoracao ir AMBIENTE INDICE MOVEL  de perto (a revisão da 2D, 17/10/2026): só os cômodos do ambiente com o MOVEL (o id:
 *                                       espelho_de_banheiro, botijao_de_gas, relogio_de_parede...), e a câmera a até 3 células da frente
 *                                       dele, dentro do cômodo, olhando para ele (o de parede, na altura dele)
 * /dd decoracao contar RAIO NOME        quantos móveis por ambiente e por tipo nos prédios a até RAIO (a conta, sem gerar o mundo)
 * /dd decoracao vitrine                 todos os móveis em grade na frente de quem chamou, nos três estados
 * /dd decoracao vitrine parte2          a parte 2 de perto (17/10/2026): os 10 móveis novos nos três estados (os de parede encostados num
 *                                       bloco), as variantes desenhadas (a mesa, a giratória, o balcão, a mesa de bar) e os emprestados (a
 *                                       luminária do metrô inteira, pendurada e caída; o varal; a mala nas três formas)
 * /dd decoracao lixo INDICE             a câmera na calçada, olhando o INDICE-ésimo monte de lixo mais perto (a 2ª leva, LixoNasRuas)
 * /dd decoracao guardado INDICE         a câmera a 3 blocos da frente do INDICE-ésimo guardado mais perto (a 3ª leva: o baú que virou móvel)
 * /dd decoracao industria MOVEL INDICE  a câmera a 3 blocos da frente do INDICE-ésimo MOVEL (o id: mesa_de_refeitorio, prateleira_porta_pallet,
 *                                       mesa_de_escritorio...) dos interiores da indústria mais perto (a 3ª leva, InterioresDaIndustria)
 * /dd decoracao foco INDICE             a câmera a 4 blocos, de cima, do INDICE-ésimo FOCO mais perto: a lixeira ou a caçamba com o lixo
 *                                       novo em volta (a atualização de variação, a frente 1L, 17/10/2026: LixoNasRuas.focosDaRua)
 * </pre>
 * AMBIENTE: escritorio, vendinha, mercado, farmacia, recepcao, enfermaria, praca e, da 2ª leva (15/10/2026), loja_de_roupa,
 * eletronicos, bar, restaurante, lanchonete, shopping, praca_de_alimentacao, escola, igreja, sala, quarto, cozinha, banheiro, quitinete e,
 * da 4ª leva (16/10/2026), oficina, lavanderia, cabeleireiro, deposito, escritorio_da_industria e, da parte 2 (17/10/2026), diretoria (a sala
 * do chefe, que só o pós-passe sabe: o ambiente final do Interiores.mobiliado) e sala_saqueada (o cômodo da cena rara; o índice conta os
 * prédios com a cena, e a busca vai a 8.000 blocos) e, da parte 3 (a 1D, 18/10/2026), saguao, espera, restituicao, revista, hangar e
 * area_de_servico (o ambiente final: a área de serviço só o pós-passe sabe) e as cenas novas teto_caido, ultima_rodada e mercado_saqueado (também
 * por /dd decoracao cena NOME INDICE); /dd decoracao vitrine parte3 põe os 10 móveis da 1D nos três estados, o aberto e o quebrado de cada um
 * que os tem (com o inteiro do lado) e as variantes da 1D. A câmera fica no canto do cômodo mais longe do meio dele
 * (numa célula sem móvel), na altura dos olhos, olhando para o meio; na praça, 6 acima, olhando para baixo. O chat e o log dizem o prédio,
 * o andar e os móveis do cômodo. ⚠ A vitrine escreve no mundo de teste.
 */
final class IrNaDecoracao {
	private IrNaDecoracao() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("dd").then(Commands.literal("decoracao")
				.then(Commands.literal("ir")
						.then(Commands.argument("ambiente", StringArgumentType.word())
								.then(Commands.argument("indice", IntegerArgumentType.integer(0, 200))
										.executes(IrNaDecoracao::ir)
										.then(Commands.argument("movel", StringArgumentType.word())
												.executes(IrNaDecoracao::ir)))))
				.then(Commands.literal("contar")
						.then(Commands.argument("raio", IntegerArgumentType.integer(64, 8000))
								.then(Commands.argument("nome", StringArgumentType.word())
										.executes(IrNaDecoracao::contar))))
				.then(Commands.literal("vitrine").executes(IrNaDecoracao::vitrine)
						.then(Commands.literal("parte2").executes(IrNaDecoracao::vitrineDaParte2))
						.then(Commands.literal("parte3").executes(IrNaDecoracao::vitrineDaParte3)))
				// a parte 3 (a 1D, 18/10/2026): a câmera no cômodo da cena (teto_caido, ultima_rodada, mercado_saqueado; e a sala_saqueada)
				.then(Commands.literal("cena")
						.then(Commands.argument("ambiente", StringArgumentType.word())
								.then(Commands.argument("indice", IntegerArgumentType.integer(0, 200))
										.executes(IrNaDecoracao::ir))))
				.then(Commands.literal("lixo")
						.then(Commands.argument("indice", IntegerArgumentType.integer(0, 200))
								.executes(IrNaDecoracao::lixo)))
				.then(Commands.literal("guardado")
						.then(Commands.argument("indice", IntegerArgumentType.integer(0, 200))
								.executes(IrNaDecoracao::guardado)))
				.then(Commands.literal("industria")
						.then(Commands.argument("movel", StringArgumentType.word())
								.then(Commands.argument("indice", IntegerArgumentType.integer(0, 200))
										.executes(IrNaDecoracao::industria))))
				.then(Commands.literal("foco")
						.then(Commands.argument("indice", IntegerArgumentType.integer(0, 200))
								.executes(IrNaDecoracao::foco)))));
	}

	/**
	 * A câmera no INDICE-ésimo FOCO mais perto (a lixeira cheia, caída ou só com o poste, ou a caçamba, com os miúdos em volta: a atualização
	 * de variação, 17/10/2026), a 4 blocos na diagonal e 3 acima, olhando para ele; o chat diz quantos miúdos a cota deixou entrar.
	 */
	private static int foco(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Rodovias rodovias = Rodovias.de(jogador.serverLevel());
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		int px = jogador.getBlockX();
		int pz = jogador.getBlockZ();
		List<com.devilsden.ruinas.cidade.PontosDeColeta.Ponto> focos = new ArrayList<>();
		for (com.devilsden.ruinas.cidade.PontosDeColeta.Ponto p : com.devilsden.ruinas.cidade.PontosDeColeta.perto(rodovias, px - 600, pz - 600, px + 600,
				pz + 600)) {
			if (com.devilsden.decoracao.LixoNasRuas.temFoco(p)) {
				focos.add(p);
			}
		}
		focos.sort(Comparator.comparingDouble(p -> Math.hypot(p.x() - px, p.z() - pz)));
		if (indice >= focos.size()) {
			ctx.getSource().sendFailure(Component.literal("[dd] só há " + focos.size() + " focos de lixo a até 600 blocos"));
			return 0;
		}
		com.devilsden.ruinas.cidade.PontosDeColeta.Ponto p = focos.get(indice);
		int miudos = 0;
		for (com.devilsden.ruinas.povoado.Povoados.Trecho t : rodovias.trechosPerto(p.x() - 4, p.z() - 4, p.x() + 4, p.z() + 4)) {
			if (t.rua() && com.devilsden.decoracao.LixoNasRuas.reta(t)) {
				for (com.devilsden.decoracao.LixoNasRuas.Lixo l : com.devilsden.decoracao.LixoNasRuas.focosDaRua(rodovias, t)) {
					miudos += Math.max(Math.abs(l.x() - p.x()), Math.abs(l.z() - p.z())) <= 3 ? 1 : 0;
				}
			}
		}
		double cx = p.x() + 0.5 + 3;
		double cz = p.z() + 0.5 + 3;
		float yaw = (float) Math.toDegrees(Math.atan2(-(p.x() + 0.5 - cx), p.z() + 0.5 - cz));
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), cx, p.y() + 3, cz, yaw, 40);
		String texto = String.format(Locale.ROOT, "[dd] decoracao foco %d: %s em (%d, %d, %d), %d miúdos em volta", indice, p.tipo() == com.devilsden.ruinas
				.cidade.PontosDeColeta.Tipo.CACAMBA ? "a caçamba" : "a lixeira", p.x(), p.y(), p.z(), miudos);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	record NoPredio(Planta planta, Predio predio) {
	}

	/**
	 * Os ambientes que só o TERMINAL do aeroporto tem (o InterioresDoAeroporto.ambientes da 1D: o térreo partido em saguão, revista e
	 * restituição; o andar de cima, a espera). O conserto da onda 1 (25/10/2026): a busca deles vai só nos terminais, e mais longe. A rodada de
	 * 18/10/2026 (o d3-dentro) achou 0 a até 8.000 blocos da metrópole (-2720, -4573): o terminal mais perto dela fica a ~12.800 (o do
	 * internacional da metrópole (7124, 4425), o ConsertoDaOnda1Test), e a busca de todos os prédios a 8.000 já levava 14 s (o servidor
	 * "Can't keep up"); a dos terminais a 32.000 leva menos de 1 s na conta dos testes.
	 */
	static final java.util.Set<Ambiente> DO_TERMINAL = java.util.EnumSet.of(Ambiente.SAGUAO, Ambiente.ESPERA, Ambiente.RESTITUICAO, Ambiente.REVISTA);
	/** Até onde o ir procura: os prédios todos (a cidade, a vila, a beira da rodovia) e só os terminais (os aeroportos, em ~20% das metrópoles). */
	static final int[] BUSCAS = {1500, 4000, 8000};
	static final int[] BUSCAS_DO_TERMINAL = {4000, 12000, 24000, 32000};

	/** O cômodo que o ir achou: a planta, o prédio, o cômodo (o mais mobiliado do ambiente no prédio) e o mobiliado do prédio. */
	record Achado(Planta planta, Predio predio, Comodos.Comodo comodo, Interiores.Mobiliado mobiliado) {
	}

	/** Os terminais dos aeroportos a até 'raio' (a caixa), do mais perto para o mais longe (o meio do prédio). */
	static List<NoPredio> terminais(Rodovias rodovias, int px, int pz, int raio) {
		List<NoPredio> lista = new ArrayList<>();
		for (com.devilsden.ruinas.cidade.PlantaDoAeroporto pa : rodovias.aeroportos().perto(px - raio, pz - raio, px + raio, pz + raio, 0)) {
			for (Predio p : pa.predios()) {
				if (p.tipo() == Predio.Tipo.TERMINAL) {
					lista.add(new NoPredio(pa, p));
				}
			}
		}
		lista.sort(Comparator.comparingDouble(n -> Math.hypot((n.predio().x0() + n.predio().x1()) / 2.0 - px,
				(n.predio().z0() + n.predio().z1()) / 2.0 - pz)));
		return lista;
	}

	/**
	 * O INDICE-ésimo prédio, do mais perto de (px, pz), que TEM um cômodo do 'alvo' com móveis (ou o cômodo da 'cena'; e, com o 'foco', só
	 * o cômodo que tem esse móvel): o cômodo mais mobiliado dele. Null se não há; 'contados'[0] diz quantos havia na última busca. Os
	 * ambientes do terminal (DO_TERMINAL) só nos terminais, a até 32.000 blocos (a caixa); o resto em todos os prédios, a até 8.000.
	 */
	static Achado achar(Rodovias rodovias, Ambiente alvo, Interiores.Cena qualCena, Mobilia foco, int indice, int px, int pz, int[] contados) {
		boolean cena = qualCena != null;
		boolean doTerminal = !cena && DO_TERMINAL.contains(alvo);
		for (int busca : doTerminal ? BUSCAS_DO_TERMINAL : BUSCAS) {
			int achados = 0;
			for (NoPredio n : doTerminal ? terminais(rodovias, px, pz, busca) : predios(rodovias, px, pz, busca, alvo)) {
				Predio p = n.predio();
				Interiores.Mobiliado mobiliado = Mobiliar.mobiliadoDoPredio(rodovias, n.planta(), p);
				if (cena && mobiliado.cena() != qualCena) {
					continue;
				}
				Volume v = rodovias.volume(p, n.planta().explosoes());
				List<Interiores.Movel> moveis = mobiliado.moveis();
				Comodos.Comodo melhor = null;
				int mais = 0;
				List<Comodos.Comodo> comodos = Interiores.comodos(p, v);
				for (int k = 0; k < comodos.size(); k++) {
					Comodos.Comodo c = comodos.get(k);
					if (cena ? k != mobiliado.comodoDaCena() : k >= mobiliado.ambientes().size() || mobiliado.ambientes().get(k) != alvo) {
						continue;
					}
					int n2 = 0;
					boolean temOFoco = foco == null;
					for (Interiores.Movel m : moveis) {
						boolean aqui = m.y() == p.piso() + c.y && c.contem(m.x() - p.x0(), m.z() - p.z0());
						n2 += aqui ? 1 : 0;
						temOFoco |= aqui && m.mobilia() == foco;
					}
					if (temOFoco && n2 > mais) {
						mais = n2;
						melhor = c;
					}
				}
				if (melhor == null) {
					continue;
				}
				if (achados++ < indice) {
					continue;
				}
				contados[0] = achados;
				return new Achado(n.planta(), p, melhor, mobiliado);
			}
			contados[0] = achados;
		}
		return null;
	}

	static List<NoPredio> predios(Rodovias rodovias, int px, int pz, int raio, Ambiente alvo) {
		List<NoPredio> lista = new ArrayList<>();
		List<Long> vistos = new ArrayList<>();
		for (Planta planta : rodovias.plantasPerto(px - raio, pz - raio, px + raio, pz + raio)) {
			for (Predio p : planta.predios()) {
				Ambiente base = Ambiente.doTipo(p.tipo());
				// o ambiente do cômodo só sai da conta (a cara da loja, a casa andar a andar): aqui basta o prédio ter ambiente; quem filtra é o ir
				boolean serve = base != Ambiente.NENHUM && (alvo == null || (alvo == Ambiente.PRACA) == (base == Ambiente.PRACA));
				if (serve && !vistos.contains(p.semente())) {
					vistos.add(p.semente());
					lista.add(new NoPredio(planta, p));
				}
			}
		}
		lista.sort(Comparator.comparingDouble(n -> Math.hypot((n.predio().x0() + n.predio().x1()) / 2.0 - px,
				(n.predio().z0() + n.predio().z1()) / 2.0 - pz)));
		return lista;
	}

	private static int ir(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Rodovias rodovias = Rodovias.de(jogador.serverLevel());
		Ambiente alvo;
		String nome = StringArgumentType.getString(ctx, "ambiente").toUpperCase(Locale.ROOT);
		// a cena rara da parte 2 (17/10/2026): o cômodo da sala saqueada (o ambiente dele é o de antes: o escritório, a delegacia...); da parte 3
		// (a 1D, 18/10/2026), as cenas novas pelo nome (teto_caido, ultima_rodada, mercado_saqueado)
		Interiores.Cena qualCena = null;
		for (Interiores.Cena c : Interiores.Cena.values()) {
			if (c.name().equals(nome)) {
				qualCena = c;
			}
		}
		boolean cena = qualCena != null;
		try {
			alvo = cena ? null : Ambiente.valueOf(nome);
		} catch (IllegalArgumentException e) {
			ctx.getSource().sendFailure(Component.literal("[dd] ambiente desconhecido: " + java.util.Arrays.toString(Ambiente.values())
					+ " ou uma cena: " + java.util.Arrays.toString(Interiores.Cena.values())));
			return 0;
		}
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		// o MOVEL de perto (opcional; a revisão da 2D): só o cômodo que o tem, e a câmera na frente dele
		Mobilia foco = null;
		String nomeDoFoco = null;
		try {
			nomeDoFoco = StringArgumentType.getString(ctx, "movel");
		} catch (IllegalArgumentException e) {
			// sem o argumento: o cômodo inteiro, como sempre
		}
		if (nomeDoFoco != null) {
			try {
				foco = Mobilia.valueOf(nomeDoFoco.toUpperCase(Locale.ROOT));
			} catch (IllegalArgumentException e) {
				ctx.getSource().sendFailure(Component.literal("[dd] móvel desconhecido: " + nomeDoFoco));
				return 0;
			}
		}
		int px = jogador.getBlockX();
		int pz = jogador.getBlockZ();
		// o índice conta os prédios que TÊM um cômodo do ambiente com móveis (a enfermaria: o hospital de mais de um andar)
		int[] achados = {0};
		long inicio = System.nanoTime();
		Achado a = achar(rodovias, alvo, qualCena, foco, indice, px, pz, achados);
		if (a != null) {
			DevilsDenDev.LOGGER.info(String.format(Locale.ROOT, "[dd] decoracao ir: achado em %.1f s, a %.0f blocos daqui", (System.nanoTime() - inicio) / 1e9,
					Math.hypot((a.predio().x0() + a.predio().x1()) / 2.0 - px, (a.predio().z0() + a.predio().z1()) / 2.0 - pz)));
			return camera(ctx, jogador, a.predio(), a.comodo(), a.mobiliado(), cena ? Ambiente.ESCRITORIO : alvo, cena ? qualCena.name().toLowerCase(Locale.ROOT)
					: null, indice, foco);
		}
		boolean doTerminal = !cena && DO_TERMINAL.contains(alvo);
		String falha = "[dd] só há " + achados[0] + " prédios com " + (cena ? qualCena : alvo) + (foco == null ? "" : " e " + foco.id()) + " mobiliado a até "
				+ (doTerminal ? BUSCAS_DO_TERMINAL[BUSCAS_DO_TERMINAL.length - 1] : BUSCAS[BUSCAS.length - 1]) + " blocos" + (doTerminal ? " (só os terminais)" : "");
		DevilsDenDev.LOGGER.info(falha);
		ctx.getSource().sendFailure(Component.literal(falha));
		return 0;
	}

	private static int camera(CommandContext<CommandSourceStack> ctx, ServerPlayer jogador, Predio p, Comodos.Comodo c, Interiores.Mobiliado mobiliado,
			Ambiente alvo, String rotulo, int indice, Mobilia foco) {
		List<Interiores.Movel> moveis = mobiliado.moveis();
		double mx = 0;
		double mz = 0;
		for (int i : c.celulas) {
			mx += i % c.largura + 0.5;
			mz += i / c.largura + 0.5;
		}
		mx /= c.tamanho();
		mz /= c.tamanho();
		java.util.Set<Long> ocupadas = new java.util.HashSet<>();
		Map<Mobilia, Integer> conta = new TreeMap<>();
		for (Interiores.Movel m : moveis) {
			if (m.y() == p.piso() + c.y && c.contem(m.x() - p.x0(), m.z() - p.z0())) {
				if (!m.mobilia().naParede()) {
					ocupadas.add(BlockPos.asLong(m.x(), m.y(), m.z()));
				}
				conta.merge(m.mobilia(), 1, Integer::sum);
			}
		}
		// os emprestados da parte 2 no cômodo (a luminária, o varal, a mala) e os do chão também ocupam a célula
		Map<String, Integer> emprestados = new TreeMap<>();
		for (Interiores.Emprestado e : mobiliado.emprestados()) {
			if (e.y() == p.piso() + c.y && c.contem(e.x() - p.x0(), e.z() - p.z0())) {
				emprestados.merge(e.qual().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
				if (e.acima() == 0) {
					ocupadas.add(BlockPos.asLong(e.x(), e.y(), e.z()));
				}
			}
		}
		int melhor = c.celulas[0];
		double longe = -1;
		for (int i : c.celulas) {
			int x = p.x0() + i % c.largura;
			int z = p.z0() + i / c.largura;
			double d = Math.hypot(i % c.largura + 0.5 - mx, i / c.largura + 0.5 - mz);
			if (!ocupadas.contains(BlockPos.asLong(x, p.piso() + c.y, z)) && d > longe) {
				longe = d;
				melhor = i;
			}
		}
		double cx = p.x0() + melhor % c.largura + 0.5;
		double cz = p.z0() + melhor / c.largura + 0.5;
		double alvoX = p.x0() + mx;
		double alvoZ = p.z0() + mz;
		float yaw = (float) Math.toDegrees(Math.atan2(-(alvoX - cx), alvoZ - cz));
		boolean aoAr = alvo == Ambiente.PRACA;
		double cy = p.piso() + c.y + (aoAr ? 6 : 0.1);
		float pitch = aoAr ? 40 : 12;
		String deQuem = "";
		if (foco != null) {
			// DE PERTO (a revisão da 2D): a câmera a até 3 células da frente do primeiro MOVEL do cômodo (sem móvel que feche a célula dela),
			// ou de um lado, ou de trás; olhando para ele, na altura dele (o de parede no bloco de cima do piso)
			for (Interiores.Movel m : moveis) {
				if (m.mobilia() != foco || m.y() != p.piso() + c.y || !c.contem(m.x() - p.x0(), m.z() - p.z0())) {
					continue;
				}
				int ix = m.x() - p.x0();
				int iz = m.z() - p.z0();
				int melhorD = 0;
				int melhorR = m.rumo();
				for (int r : new int[] {m.rumo() & 3, (m.rumo() + 1) & 3, (m.rumo() + 3) & 3, (m.rumo() + 2) & 3}) {
					int d = 0;
					for (int k = 1; k <= 3 && c.contem(ix + k * Comodos.DX[r], iz + k * Comodos.DZ[r]); k++) {
						d = k;
					}
					while (d > 0 && ocupadas.contains(BlockPos.asLong(m.x() + d * Comodos.DX[r], m.y(), m.z() + d * Comodos.DZ[r]))) {
						d--;
					}
					if (d > melhorD) {
						melhorD = d;
						melhorR = r;
					}
					if (d >= 2) {
						break;
					}
				}
				if (melhorD > 0) {
					cx = m.x() + 0.5 + melhorD * Comodos.DX[melhorR];
					cz = m.z() + 0.5 + melhorD * Comodos.DZ[melhorR];
					yaw = (float) Math.toDegrees(Math.atan2(-(m.x() + 0.5 - cx), m.z() + 0.5 - cz));
					double altura = m.mobilia().naParede() ? 1.5 : 0.45;
					pitch = (float) Math.toDegrees(Math.atan2(0.1 + 1.62 - altura, melhorD));
					deQuem = String.format(Locale.ROOT, "; de perto: %s em (%d, %d, %d), a %d", foco.id(), m.x(), m.y(), m.z(), melhorD);
				}
				break;
			}
		}
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), cx, cy, cz, yaw, pitch);
		String texto = String.format(Locale.ROOT, "[dd] decoracao %s %d: %s em (%d, %d) a (%d, %d), andar y %d, estado %.2f, cômodo de %d células: %s%s%s",
				rotulo != null ? rotulo : alvo.name().toLowerCase(Locale.ROOT), indice, p.tipo(), p.x0(), p.z0(), p.x1(), p.z1(), c.y, p.estado(),
				c.tamanho(), conta, emprestados.isEmpty() ? "" : "; emprestados " + emprestados, deQuem);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	private static int contar(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Rodovias rodovias = Rodovias.de(jogador.serverLevel());
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		String nome = StringArgumentType.getString(ctx, "nome");
		Map<String, Map<String, Integer>> porAmbiente = new TreeMap<>();
		Map<String, Integer> predios = new TreeMap<>();
		Map<String, Integer> cenas = new TreeMap<>();
		for (NoPredio n : predios(rodovias, jogador.getBlockX(), jogador.getBlockZ(), raio, null)) {
			Predio p = n.predio();
			predios.merge(p.tipo().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
			Volume v = rodovias.volume(p, n.planta().explosoes());
			Interiores.Mobiliado mobiliado = Mobiliar.mobiliadoDoPredio(rodovias, n.planta(), p);
			List<Comodos.Comodo> comodos = Interiores.comodos(p, v);
			if (mobiliado.cena() != null) {
				cenas.merge(mobiliado.cena().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
			}
			for (int k = 0; k < comodos.size() && k < mobiliado.ambientes().size(); k++) {
				Comodos.Comodo c = comodos.get(k);
				String a = mobiliado.ambientes().get(k).name().toLowerCase(Locale.ROOT);
				for (Interiores.Movel m : mobiliado.moveis()) {
					if (m.y() == p.piso() + c.y && c.contem(m.x() - p.x0(), m.z() - p.z0())) {
						porAmbiente.computeIfAbsent(a, chave -> new TreeMap<>()).merge(m.mobilia().id(), 1, Integer::sum);
					}
				}
				// os emprestados da parte 2 (17/10/2026), com o prefixo do mod de onde vêm
				for (Interiores.Emprestado e : mobiliado.emprestados()) {
					if (e.y() == p.piso() + c.y && c.contem(e.x() - p.x0(), e.z() - p.z0())) {
						porAmbiente.computeIfAbsent(a, chave -> new TreeMap<>()).merge("emprestado:" + e.qual().name().toLowerCase(Locale.ROOT), 1,
								Integer::sum);
					}
				}
			}
		}
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("centro", Map.of("x", jogador.getBlockX(), "z", jogador.getBlockZ()));
		json.put("raio", raio);
		json.put("predios", predios);
		json.put("moveis", porAmbiente);
		json.put("cenas", cenas);
		try {
			Path pasta = ctx.getSource().getServer().getServerDirectory().toPath().resolve("saida").resolve(nome);
			Files.createDirectories(pasta);
			Files.writeString(pasta.resolve("decoracao.json"), new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(json),
					StandardCharsets.UTF_8);
		} catch (IOException e) {
			ctx.getSource().sendFailure(Component.literal("[dd] não deu para gravar a contagem: " + e));
			return 0;
		}
		Map<String, Integer> resumo = new TreeMap<>();
		porAmbiente.forEach((a, m) -> resumo.put(a, m.values().stream().mapToInt(Integer::intValue).sum()));
		String texto = "[dd] decoracao contar " + raio + ": prédios " + predios + "; móveis por ambiente " + resumo + "; cenas " + cenas;
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	private static int vitrine(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = jogador.serverLevel();
		int x0 = jogador.getBlockX() - 25;
		int y = jogador.getBlockY();
		int z0 = jogador.getBlockZ() + 4;
		Mobilia[] todos = Mobilia.values();
		Map<Mobilia, Integer> coluna = new EnumMap<>(Mobilia.class);
		for (int i = 0; i < todos.length; i++) {
			coluna.put(todos[i], i);
		}
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		// o chão de concreto e o ar em cima: 3 fileiras (o inteiro, o gasto, o tombado) de 2 em 2, 17 móveis por linha (a 2ª leva: 85 móveis, 5 linhas)
		for (Mobilia m : todos) {
			int i = coluna.get(m);
			for (int e = 0; e < 3; e++) {
				int x = x0 + (i % 17) * 3;
				int z = z0 + (i / 17) * 10 + e * 3;
				for (int dx = -1; dx <= 1; dx++) {
					for (int dz = -1; dz <= 1; dz++) {
						level.setBlock(pos.set(x + dx, y - 1, z + dz), Blocks.GRAY_CONCRETE.defaultBlockState(), 2);
						for (int dy = 0; dy < 3; dy++) {
							level.setBlock(pos.set(x + dx, y + dy, z + dz), Blocks.AIR.defaultBlockState(), 2);
						}
					}
				}
				Mobilia.Estado estado = Mobilia.Estado.values()[e];
				BlockState s = BlocosDaDecoracao.bloco(m).estado(0, estado);
				if (m.duplo()) {
					level.setBlock(pos.set(x, y, z), s.setValue(BlocoMovelDuplo.PARTE, BlocoMovelDuplo.Parte.CABECEIRA), 2);
					level.setBlock(pos.set(x, y, z - 1), s.setValue(BlocoMovelDuplo.PARTE, BlocoMovelDuplo.Parte.PES), 2);
				} else {
					level.setBlock(pos.set(x, y, z), s, 2);
				}
			}
		}
		jogador.teleportTo(level, x0 + 25, y + 12, z0 - 10, 0, 45);
		ctx.getSource().sendSuccess(() -> Component.literal("[dd] decoracao vitrine: " + todos.length + " móveis nos 3 estados"), false);
		return 1;
	}

	/**
	 * A VITRINE DA PARTE 2 (17/10/2026), de perto: os 10 móveis novos nos três estados (os de parede no bloco de cima do piso, encostados num
	 * bloco de concreto atrás, como no mundo), as variantes desenhadas (cada uma inteira) e os emprestados (a luminária do metrô inteira e
	 * pendurada debaixo de uma laje e caída no chão; o varal entre dois blocos; a mala deitada, de pé e aberta), em fileiras de 2 em 2.
	 */
	private static int vitrineDaParte2(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = jogador.serverLevel();
		int x0 = jogador.getBlockX() - 10;
		int y = jogador.getBlockY();
		int z0 = jogador.getBlockZ() + 4;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		// o chão e o ar: 22 x 16 blocos
		for (int x = x0 - 1; x <= x0 + 21; x++) {
			for (int z = z0 - 1; z <= z0 + 15; z++) {
				level.setBlock(pos.set(x, y - 1, z), Blocks.GRAY_CONCRETE.defaultBlockState(), 2);
				for (int dy = 0; dy < 4; dy++) {
					level.setBlock(pos.set(x, y + dy, z), Blocks.AIR.defaultBlockState(), 2);
				}
			}
		}
		// os novos (a fileira de cada estado; o de parede no bloco de cima, com a parede atrás: o bloco ao sul, para o rumo norte)
		Mobilia[] novos = {Mobilia.CADEIRA_DE_DIRETOR, Mobilia.CADEIRA_FIXA, Mobilia.ARQUIVO_REVIRADO, Mobilia.PAPEIS_ESPALHADOS,
				Mobilia.RELOGIO_DE_PAREDE, Mobilia.EXTINTOR, Mobilia.ESPELHO_DE_BANHEIRO, Mobilia.BOTIJAO_DE_GAS, Mobilia.CADEIRA_EM_LONGARINA,
				Mobilia.LIVROS_CAIDOS};
		for (int i = 0; i < novos.length; i++) {
			for (int e = 0; e < 3; e++) {
				int x = x0 + i * 2;
				int z = z0 + e * 2;
				Mobilia.Estado estado = Mobilia.Estado.values()[e];
				BlockState s = BlocosDaDecoracao.bloco(novos[i]).estado(0, estado);
				if (novos[i].naParede()) {
					level.setBlock(pos.set(x, y + 1, z + 1), Blocks.WHITE_CONCRETE.defaultBlockState(), 2);
					level.setBlock(pos.set(x, y + 1, z), s, 2);
				} else {
					level.setBlock(pos.set(x, y, z), s, 2);
				}
			}
		}
		// as variantes (cada uma inteira, na fileira do móvel)
		int linha = 0;
		for (Mobilia m : Mobilia.values()) {
			if (m.variantes() <= 1) {
				continue;
			}
			for (int v = 0; v < m.variantes(); v++) {
				level.setBlock(pos.set(x0 + v * 2, y, z0 + 7 + linha * 2), BlocosDaDecoracao.bloco(m).estado(0, Mobilia.Estado.INTEIRO, v), 2);
			}
			linha++;
		}
		// os emprestados: a luminária (inteira e pendurada debaixo da laje; caída), o varal entre dois blocos, a mala nas três formas
		int ze = z0 + 7;
		int xe = x0 + 14;
		for (int f = 0; f < 3; f++) {
			BlockState luz = com.devilsden.ruinas.BlocosDoMetro.LUMINARIA_DE_TETO.defaultBlockState()
					.setValue(com.devilsden.ruinas.bloco.LuminariaDeTeto.ESTADO, com.devilsden.ruinas.bloco.LuminariaDeTeto.Estado.values()[f]);
			if (f < 2) {
				level.setBlock(pos.set(xe + f * 2, y + 3, ze), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
				level.setBlock(pos.set(xe + f * 2, y + 2, ze), luz, 2);
			} else {
				level.setBlock(pos.set(xe + f * 2, y, ze), luz, 2);
			}
		}
		level.setBlock(pos.set(xe - 1, y + 1, ze + 3), Blocks.WHITE_CONCRETE.defaultBlockState(), 2);
		level.setBlock(pos.set(xe + 3, y + 1, ze + 3), Blocks.WHITE_CONCRETE.defaultBlockState(), 2);
		for (int k = 0; k < 3; k++) {
			level.setBlock(pos.set(xe + k, y + 1, ze + 3), com.devilsden.ruinas.BlocosMilitares.VARAL.defaultBlockState(), 2);
		}
		for (int f = 0; f < 3; f++) {
			level.setBlock(pos.set(xe + f * 2, y, ze + 6), com.devilsden.carros.BlocosCarros.MALA.estado(f, f, 0), 2);
		}
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(level, x0 + 10.5, y + 6, z0 - 5, 0, 38);
		ctx.getSource().sendSuccess(() -> Component.literal("[dd] decoracao vitrine parte2: " + novos.length
				+ " móveis novos nos 3 estados, as variantes e os emprestados"), false);
		return 1;
	}

	/**
	 * A VITRINE DA PARTE 3 (a 1D, 18/10/2026), de perto: os 10 móveis novos da 1D nos três estados (a TV no suporte no bloco de cima do piso,
	 * com a parede atrás); o ABERTO e o QUEBRADO de cada móvel que os tem, com o inteiro do lado (a cama, as duas metades); as variantes dos
	 * móveis da 1D (a gôndola, as prateleiras, os caixas, o check-in, o assento, as caídas, os produtos, o berço, a TV, o colchão).
	 */
	private static int vitrineDaParte3(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = jogador.serverLevel();
		int x0 = jogador.getBlockX() - 12;
		int y = jogador.getBlockY();
		int z0 = jogador.getBlockZ() + 4;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int x = x0 - 1; x <= x0 + 25; x++) {
			for (int z = z0 - 1; z <= z0 + 47; z++) {
				level.setBlock(pos.set(x, y - 1, z), Blocks.GRAY_CONCRETE.defaultBlockState(), 2);
				for (int dy = 0; dy < 4; dy++) {
					level.setBlock(pos.set(x, y + dy, z), Blocks.AIR.defaultBlockState(), 2);
				}
			}
		}
		Mobilia[] novos = {Mobilia.BUFFET, Mobilia.MACA, Mobilia.TV_NO_SUPORTE, Mobilia.COLCHAO_NO_CHAO, Mobilia.TANQUE_DE_LAVAR,
				Mobilia.BALCAO_DE_CHECK_IN, Mobilia.ASSENTO_DE_EMBARQUE, Mobilia.PRATELEIRAS_CAIDAS, Mobilia.PRODUTOS_NO_CHAO, Mobilia.BERCO};
		for (int i = 0; i < novos.length; i++) {
			for (int e = 0; e < 3; e++) {
				int x = x0 + i * 2;
				int z = z0 + e * 2;
				BlockState s = BlocosDaDecoracao.bloco(novos[i]).estado(0, Mobilia.Estado.values()[e]);
				if (novos[i].naParede()) {
					level.setBlock(pos.set(x, y + 1, z + 1), Blocks.WHITE_CONCRETE.defaultBlockState(), 2);
					level.setBlock(pos.set(x, y + 1, z), s, 2);
				} else {
					level.setBlock(pos.set(x, y, z), s, 2);
				}
			}
		}
		// o aberto e o quebrado (com o inteiro do lado): os de parede no bloco de cima, com a parede atrás; a cama, as duas metades
		int k = 0;
		for (Mobilia m : Mobilia.values()) {
			if (!m.abre() && !m.quebra()) {
				continue;
			}
			int x = x0 + (k % 12) * 2;
			int z = z0 + 8 + (k / 12) * 6;
			Mobilia.Estado novo = m.abre() ? Mobilia.Estado.ABERTO : Mobilia.Estado.QUEBRADO;
			for (int e = 0; e < 2; e++) {
				BlockState s = BlocosDaDecoracao.bloco(m).estado(0, e == 0 ? Mobilia.Estado.INTEIRO : novo);
				int zz = z + e * 3;
				if (m.naParede()) {
					level.setBlock(pos.set(x, y + 1, zz + 1), Blocks.WHITE_CONCRETE.defaultBlockState(), 2);
					level.setBlock(pos.set(x, y + 1, zz), s, 2);
				} else if (m.duplo()) {
					level.setBlock(pos.set(x, y, zz + 1), s.setValue(BlocoMovelDuplo.PARTE, BlocoMovelDuplo.Parte.CABECEIRA), 2);
					level.setBlock(pos.set(x, y, zz), s.setValue(BlocoMovelDuplo.PARTE, BlocoMovelDuplo.Parte.PES), 2);
				} else {
					level.setBlock(pos.set(x, y, zz), s, 2);
				}
			}
			k++;
		}
		// as variantes dos móveis da 1D (cada uma inteira, na fileira do móvel)
		Mobilia[] comVariante = {Mobilia.GONDOLA, Mobilia.PRATELEIRA_DE_PAREDE, Mobilia.PRATELEIRA_DE_REMEDIOS, Mobilia.BALCAO_COM_CAIXA,
				Mobilia.CAIXA_DE_MERCADO, Mobilia.BALCAO_DE_CHECK_IN, Mobilia.ASSENTO_DE_EMBARQUE, Mobilia.PRATELEIRAS_CAIDAS, Mobilia.PRODUTOS_NO_CHAO,
				Mobilia.BERCO, Mobilia.TV_NO_SUPORTE, Mobilia.COLCHAO_NO_CHAO};
		for (int linha = 0; linha < comVariante.length; linha++) {
			Mobilia m = comVariante[linha];
			for (int v = 0; v < m.variantes(); v++) {
				int x = x0 + v * 2;
				int z = z0 + 22 + linha * 2;
				BlockState s = BlocosDaDecoracao.bloco(m).estado(0, Mobilia.Estado.INTEIRO, v);
				if (m.naParede()) {
					level.setBlock(pos.set(x, y + 1, z + 1), Blocks.WHITE_CONCRETE.defaultBlockState(), 2);
					level.setBlock(pos.set(x, y + 1, z), s, 2);
				} else {
					level.setBlock(pos.set(x, y, z), s, 2);
				}
			}
		}
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(level, x0 + 11.5, y + 7, z0 - 6, 0, 40);
		ctx.getSource().sendSuccess(() -> Component.literal("[dd] decoracao vitrine parte3: os 10 da 1D nos 3 estados, o aberto e o quebrado, as variantes"), false);
		return 1;
	}

	/** A câmera a 3 blocos da frente do móvel (no rumo dele), na altura dos olhos, olhando para ele. */
	private static int olhar(CommandContext<CommandSourceStack> ctx, ServerPlayer jogador, int x, int y, int z, int rumo, String texto) {
		double cx = x + 0.5 + 3 * Comodos.DX[rumo & 3];
		double cz = z + 0.5 + 3 * Comodos.DZ[rumo & 3];
		float yaw = (float) Math.toDegrees(Math.atan2(-(x + 0.5 - cx), z + 0.5 - cz));
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), cx, y + 0.1, cz, yaw, 20);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/** O INDICE-ésimo guardado (o baú que virou móvel) dos prédios mais perto. */
	private static int guardado(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Rodovias rodovias = Rodovias.de(jogador.serverLevel());
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		int px = jogador.getBlockX();
		int pz = jogador.getBlockZ();
		List<Object[]> todos = new ArrayList<>();
		for (Planta planta : rodovias.plantasPerto(px - 1500, pz - 1500, px + 1500, pz + 1500)) {
			for (Predio p : planta.predios()) {
				for (com.devilsden.decoracao.Guardados.Guardado g : Mobiliar.guardadosDoPredio(rodovias, planta, p)) {
					todos.add(new Object[] {g, p});
				}
			}
		}
		todos.sort(Comparator.comparingDouble(o -> {
			com.devilsden.decoracao.Guardados.Guardado g = (com.devilsden.decoracao.Guardados.Guardado) o[0];
			return Math.hypot(g.x() - px, g.z() - pz);
		}));
		if (indice >= todos.size()) {
			ctx.getSource().sendFailure(Component.literal("[dd] só há " + todos.size() + " guardados a até 1500 blocos"));
			return 0;
		}
		com.devilsden.decoracao.Guardados.Guardado g = (com.devilsden.decoracao.Guardados.Guardado) todos.get(indice)[0];
		Predio p = (Predio) todos.get(indice)[1];
		return olhar(ctx, jogador, g.x(), g.y(), g.z(), g.rumo(), String.format(Locale.ROOT, "[dd] decoracao guardado %d: %s (%s) em (%d, %d, %d), %s %s",
				indice, g.mobilia().id(), g.barril() ? "era barril" : "era baú", g.x(), g.y(), g.z(), p.tipo(), g.estado()));
	}

	/** O INDICE-ésimo móvel do tipo dado nos interiores da indústria mais perto. */
	private static int industria(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Mobilia alvo;
		try {
			alvo = Mobilia.valueOf(StringArgumentType.getString(ctx, "movel").toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			ctx.getSource().sendFailure(Component.literal("[dd] móvel desconhecido"));
			return 0;
		}
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		int px = jogador.getBlockX();
		int pz = jogador.getBlockZ();
		com.devilsden.ruinas.industria.IndustriasDoMundo mundo = com.devilsden.ruinas.industria.IndustriasDoMundo.de(jogador.serverLevel());
		for (int raio : new int[] {4000, 16000}) {
			List<Interiores.Movel> achados = new ArrayList<>();
			for (com.devilsden.ruinas.industria.PlantaDaIndustria p : mundo.perto(px - raio, pz - raio, px + raio, pz + raio, 0)) {
				List<Interiores.Movel> todos = new ArrayList<>(Mobiliar.daObra(p.entrada(), com.devilsden.decoracao.InterioresDaIndustria.DeQue.ENTRADA, 0.6));
				for (com.devilsden.ruinas.industria.PlantaDaIndustria.LoteNoMundo l : p.lotes()) {
					todos.addAll(Mobiliar.daObra(l.colocada(), com.devilsden.decoracao.InterioresDaIndustria.deQue(l.tipo()), l.estado()));
				}
				for (Interiores.Movel m : todos) {
					if (m.mobilia() == alvo) {
						achados.add(m);
					}
				}
			}
			achados.sort(Comparator.comparingDouble(m -> Math.hypot(m.x() - px, m.z() - pz)));
			if (indice < achados.size()) {
				Interiores.Movel m = achados.get(indice);
				return olhar(ctx, jogador, m.x(), m.y(), m.z(), m.rumo(), String.format(Locale.ROOT, "[dd] decoracao industria %s %d: em (%d, %d, %d), %s",
						alvo.id(), indice, m.x(), m.y(), m.z(), m.estado()));
			}
		}
		ctx.getSource().sendFailure(Component.literal("[dd] nenhum " + alvo.id() + " " + indice + " nos distritos a até 16000 blocos"));
		return 0;
	}

	/** A câmera a 5 blocos de um monte de lixo da calçada (o INDICE-ésimo mais perto, num raio de 20 chunks), olhando para ele. */
	private static int lixo(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Rodovias rodovias = Rodovias.de(jogador.serverLevel());
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		int px = jogador.getBlockX();
		int pz = jogador.getBlockZ();
		List<com.devilsden.decoracao.LixoNasRuas.Lixo> todos = new ArrayList<>();
		for (int cx = (px >> 4) - 20; cx <= (px >> 4) + 20; cx++) {
			for (int cz = (pz >> 4) - 20; cz <= (pz >> 4) + 20; cz++) {
				todos.addAll(com.devilsden.decoracao.LixoNasRuas.doChunk(rodovias.trechosPerto(cx * 16, cz * 16, cx * 16 + 15, cz * 16 + 15), cx * 16,
						cz * 16));
			}
		}
		todos.sort(Comparator.comparingDouble(l -> Math.hypot(l.x() - px, l.z() - pz)));
		if (indice >= todos.size()) {
			ctx.getSource().sendFailure(Component.literal("[dd] só há " + todos.size() + " montes de lixo a até 20 chunks"));
			return 0;
		}
		com.devilsden.decoracao.LixoNasRuas.Lixo l = todos.get(indice);
		double topo = com.devilsden.ruinas.estrada.Leito.topoDaCalcada(rodovias.desgaste(), l.x(), l.z(),
				rodovias.greide().altura(l.leito().rua(), l.leito().estacao()));
		// a câmera ao longo da calçada (o eixo da rua: o lado mais comprido do trecho perto), 5 blocos antes, olhando para o monte
		double cx = l.x() + 0.5 - 5;
		double cz = l.z() + 0.5;
		float yaw = (float) Math.toDegrees(Math.atan2(-(l.x() + 0.5 - cx), l.z() + 0.5 - cz));
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), cx, Math.floor(topo) + 2, cz, yaw, 25);
		String texto = String.format(Locale.ROOT, "[dd] decoracao lixo %d: %s em (%d, %d), topo da calçada %.1f, rua %s", indice,
				l.mobilia().id(), l.x(), l.z(), topo, l.leito().rua().via());
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
