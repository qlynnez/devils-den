package com.devilsden.dev;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Predicate;

import com.devilsden.decoracao.Ambiente;
import com.devilsden.decoracao.BlocosDaDecoracao;
import com.devilsden.decoracao.Comodos;
import com.devilsden.decoracao.InterioresDaEmergencia;
import com.devilsden.decoracao.Interiores;
import com.devilsden.decoracao.Mobilia;
import com.devilsden.decoracao.Mobiliar;
import com.devilsden.decoracao.bloco.BlocoMovelDuplo;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Rodovias;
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
import net.minecraft.world.level.block.state.BlockState;

/**
 * A câmera e a contagem da frente 2A da decoração parte 3 (a onda 2, 31/10/2026: a emergência e o aeroporto por dentro):
 * <pre>
 * /dd publicos2a ir COISA INDICE VISTA DIST ALT
 * /dd publicos2a contar RAIO
 * /dd publicos2a vitrine          (e /dd publicos2a vitrine ver N: a câmera de frente para a fileira N)
 * </pre>
 * O "ir" acha as coisas da 2A (COISAS: os cômodos novos, as peças e as variantes que valem mostrar, a cena) a até as buscas de cada uma, da
 * mais perto para a mais longe, e põe a câmera como o /dd coleta ir (IrNaColeta.voar); dentro do prédio a câmera do voar fica longe: o roteiro
 * a põe pelo tp, no ponto que o log deu. O terminal só pelos aeroportos (IrNaDecoracao.terminais: a até 32.000, o conserto da onda 1); o
 * presídio pelo índice dos presídios (a até 64.000); a delegacia, o quartel e a casa pelas plantas da caixa, a até 16.000 (a lição da 2S: a
 * caixa de 32.000 das plantas trava o servidor). Conta pura (o Publicos2ANasBuscasTest a mede na semente 20261003).
 */
final class IrNosPublicos2A {
	/** Um alvo: o lugar (o y do bloco do móvel, ou o do chão do cômodo), o rumo da câmera (graus, o do jogo) e o texto do log. */
	record Alvo(double x, double y, double z, float rumo, String texto) {
	}

	/** Onde a coisa mora: o terminal, o presídio ou a cidade (a delegacia, o quartel, a casa). */
	enum Onde {
		TERMINAL, PRESIDIO, CIDADE
	}

	/** Uma coisa da 2A: onde mora, os tipos de prédio, o móvel (o predicado) ou o cômodo (o ambiente final). */
	record Coisa(Onde onde, Predicate<Predio> tipo, Predicate<Interiores.Movel> peca, Ambiente comodo, boolean deCima, boolean aCeuAberto) {
	}

	static final int[] BUSCAS_DO_TERMINAL = {4000, 12000, 24000, 32000};
	static final int[] BUSCAS_DO_PRESIDIO = {4000, 16000, 32000, 64000};
	static final int[] BUSCAS_DA_CIDADE = {2000, 6000, 16000};

	private static Predicate<Interiores.Movel> m(Mobilia qual, Predicate<Interiores.Movel> e) {
		return x -> x.mobilia() == qual && e.test(x);
	}

	private static boolean de(Interiores.Movel x, int... vs) {
		for (int v : vs) {
			if (x.variante() == v) {
				return true;
			}
		}
		return false;
	}

	private static boolean tombado(Interiores.Movel x) {
		return x.estado() == Mobilia.Estado.TOMBADO;
	}

	static final Predicate<Predio> TERMINAL = p -> p.tipo() == Predio.Tipo.TERMINAL;
	static final Predicate<Predio> PRESIDIO = p -> p.tipo() == Predio.Tipo.PRESIDIO;
	static final Predicate<Predio> DELEGACIA = p -> p.tipo() == Predio.Tipo.DELEGACIA;
	static final Predicate<Predio> QUARTEL = p -> p.tipo() == Predio.Tipo.BOMBEIROS;
	static final Predicate<Predio> CASA = p -> p.tipo() == Predio.Tipo.CASA || p.tipo() == Predio.Tipo.SOBRADO;

	/** As coisas que se procuram (a ordem do roteiro). */
	static final Map<String, Coisa> COISAS = new java.util.LinkedHashMap<>();

	static {
		Onde t = Onde.TERMINAL;
		COISAS.put("saguao_sem_teto", new Coisa(t, TERMINAL, null, Ambiente.SAGUAO, false, true));
		COISAS.put("check_in_sem_teto", new Coisa(t, TERMINAL, m(Mobilia.BALCAO_DE_CHECK_IN, x -> true), null, false, true));
		COISAS.put("esteira", new Coisa(t, TERMINAL, m(Mobilia.ESTEIRA_DE_BAGAGEM, x -> de(x, 0, 4, 5)), null, false, false));
		COISAS.put("esteira_boca", new Coisa(t, TERMINAL, m(Mobilia.ESTEIRA_DE_BAGAGEM, x -> de(x, 2, 3)), null, false, false));
		COISAS.put("esteira_mala", new Coisa(t, TERMINAL, m(Mobilia.ESTEIRA_DE_BAGAGEM, x -> de(x, 5)), null, false, false));
		COISAS.put("serpentina", new Coisa(t, TERMINAL, m(Mobilia.ORGANIZADOR_DE_FILA, x -> de(x, 4)), Ambiente.SAGUAO, false, false));
		COISAS.put("fila_do_ultimo_voo", new Coisa(t, TERMINAL, null, null, false, false));
		COISAS.put("organizador_arrebentado", new Coisa(t, TERMINAL, m(Mobilia.ORGANIZADOR_DE_FILA, x -> de(x, 3)), null, false, false));
		COISAS.put("carrinho", new Coisa(t, TERMINAL, m(Mobilia.CARRINHO_DE_BAGAGEM, x -> de(x, 0, 1, 2, 4, 5) && !tombado(x)), null, false, false));
		COISAS.put("carrinho_com_mala", new Coisa(t, TERMINAL, m(Mobilia.CARRINHO_DE_BAGAGEM, x -> de(x, 1) && !tombado(x)), null, false, false));
		COISAS.put("carrinhos_encaixados", new Coisa(t, TERMINAL, m(Mobilia.CARRINHO_DE_BAGAGEM, x -> de(x, 3)), null, false, false));
		COISAS.put("carrinho_tombado", new Coisa(t, TERMINAL, m(Mobilia.CARRINHO_DE_BAGAGEM, IrNosPublicos2A::tombado), null, false, false));
		COISAS.put("monitor", new Coisa(t, TERMINAL, m(Mobilia.MONITOR_DE_VOO, x -> de(x, 0, 1, 2, 3) && !tombado(x)), null, false, false));
		COISAS.put("monitor_torto", new Coisa(t, TERMINAL, m(Mobilia.MONITOR_DE_VOO, x -> de(x, 4) && !tombado(x)), null, false, false));
		COISAS.put("monitor_caido", new Coisa(t, TERMINAL, m(Mobilia.MONITOR_DE_VOO, IrNosPublicos2A::tombado), null, false, false));
		COISAS.put("placa", new Coisa(t, TERMINAL, m(Mobilia.PLACA_DE_PICTOGRAMA, x -> x.variante() <= 11 && !tombado(x)), null, false, false));
		COISAS.put("placa_pendurada", new Coisa(t, TERMINAL, m(Mobilia.PLACA_DE_PICTOGRAMA, x -> de(x, 12, 13) && !tombado(x)), null, false, false));
		COISAS.put("placa_na_parede", new Coisa(t, TERMINAL, m(Mobilia.PLACA_DE_PICTOGRAMA, x -> de(x, 14, 15) && !tombado(x)), null, false, false));
		COISAS.put("placa_caida", new Coisa(t, TERMINAL, m(Mobilia.PLACA_DE_PICTOGRAMA, IrNosPublicos2A::tombado), null, false, false));
		COISAS.put("painel", new Coisa(t, TERMINAL, m(Mobilia.PAINEL_DE_PALHETAS, x -> x.variante() <= 4 && !tombado(x)), null, false, false));
		COISAS.put("painel_suspenso", new Coisa(t, TERMINAL, m(Mobilia.PAINEL_DE_PALHETAS, x -> de(x, 5, 6) && !tombado(x)), null, false, false));
		COISAS.put("palhetas_no_chao", new Coisa(t, TERMINAL, m(Mobilia.PAINEL_DE_PALHETAS, IrNosPublicos2A::tombado), null, false, false));
		COISAS.put("raio_x", new Coisa(t, TERMINAL, m(Mobilia.ESTEIRA_DE_RAIO_X, x -> !x.pes() && de(x, 0, 1, 3, 4, 5)), null, false, false));
		COISAS.put("raio_x_arrombado", new Coisa(t, TERMINAL, m(Mobilia.ESTEIRA_DE_RAIO_X, x -> !x.pes() && de(x, 2)), null, false, false));
		COISAS.put("portico", new Coisa(t, TERMINAL, m(Mobilia.PORTICO_DETECTOR, x -> !tombado(x)), null, false, false));
		COISAS.put("portico_tombado", new Coisa(t, TERMINAL, m(Mobilia.PORTICO_DETECTOR, IrNosPublicos2A::tombado), null, false, false));
		COISAS.put("bandejas", new Coisa(t, TERMINAL, m(Mobilia.BANDEJAS_DA_REVISTA, x -> true), null, false, false));
		COISAS.put("balcao_do_portao", new Coisa(t, TERMINAL, m(Mobilia.BALCAO_DO_PORTAO, x -> !tombado(x)), null, false, false));
		Onde pr = Onde.PRESIDIO;
		COISAS.put("administracao", new Coisa(pr, PRESIDIO, null, Ambiente.ADMINISTRACAO, false, false));
		COISAS.put("revista_do_presidio", new Coisa(pr, PRESIDIO, null, Ambiente.REVISTA, false, false));
		COISAS.put("enfermaria_do_presidio", new Coisa(pr, PRESIDIO, null, Ambiente.ENFERMARIA, false, false));
		COISAS.put("oficina_do_presidio", new Coisa(pr, PRESIDIO, null, Ambiente.OFICINA_DO_PRESIDIO, false, false));
		COISAS.put("riscos_do_presidio", new Coisa(pr, PRESIDIO, m(Mobilia.RISCOS_NA_PAREDE, x -> true), null, false, false));
		Onde c = Onde.CIDADE;
		COISAS.put("garagem", new Coisa(c, QUARTEL, null, Ambiente.GARAGEM_DOS_BOMBEIROS, false, false));
		COISAS.put("cabideiro", new Coisa(c, QUARTEL, m(Mobilia.EPI_DE_PRONTIDAO, x -> x.variante() <= 2 && !tombado(x)), null, false, false));
		COISAS.put("kit", new Coisa(c, QUARTEL, m(Mobilia.EPI_DE_PRONTIDAO, x -> x.variante() >= 3), null, false, false));
		COISAS.put("roupa", new Coisa(c, QUARTEL, m(Mobilia.ROUPA_DE_PROTECAO_QUIMICA, x -> !tombado(x)), null, false, false));
		COISAS.put("roupa_caida", new Coisa(c, QUARTEL, m(Mobilia.ROUPA_DE_PROTECAO_QUIMICA, IrNosPublicos2A::tombado), null, false, false));
		COISAS.put("mancha", new Coisa(c, QUARTEL, m(Mobilia.MANCHA_NA_BAIA, x -> true), null, false, false));
		COISAS.put("plantao", new Coisa(c, QUARTEL, null, Ambiente.PLANTAO, false, false));
		COISAS.put("central", new Coisa(c, x -> DELEGACIA.test(x) || QUARTEL.test(x), m(Mobilia.CENTRAL_DE_RADIO, x -> true), null, false, false));
		COISAS.put("radio_na_mesa", new Coisa(c, x -> DELEGACIA.test(x) || QUARTEL.test(x), m(Mobilia.MESA_DE_ESCRITORIO, x -> de(x, 6)), null, false, false));
		COISAS.put("alojamento", new Coisa(c, QUARTEL, null, Ambiente.ALOJAMENTO_DOS_BOMBEIROS, false, false));
		COISAS.put("interrogatorio", new Coisa(c, DELEGACIA, null, Ambiente.INTERROGATORIO, false, false));
		COISAS.put("investigadores", new Coisa(c, DELEGACIA, null, Ambiente.DELEGACIA, true, false));
		COISAS.put("mesa_chumbada", new Coisa(c, DELEGACIA, m(Mobilia.MESA_DE_INTERROGATORIO, x -> true), null, false, false));
		COISAS.put("quadro", new Coisa(c, DELEGACIA, m(Mobilia.QUADRO_DE_INVESTIGACAO, x -> de(x, 1, 2)), null, false, false));
		COISAS.put("quadro_despencado", new Coisa(c, DELEGACIA, m(Mobilia.QUADRO_DE_INVESTIGACAO, x -> de(x, 3, 5)), null, false, false));
		COISAS.put("riscos", new Coisa(c, DELEGACIA, m(Mobilia.RISCOS_NA_PAREDE, x -> x.variante() <= 5), null, false, false));
		COISAS.put("marcas_de_altura", new Coisa(c, CASA, m(Mobilia.RISCOS_NA_PAREDE, x -> de(x, 6)), null, false, false));
	}

	private IrNosPublicos2A() {
	}

	/** As buscas de 'coisa' (do terminal, do presídio ou da cidade). */
	static int[] buscas(String coisa) {
		return switch (COISAS.get(coisa).onde()) {
			case TERMINAL -> BUSCAS_DO_TERMINAL;
			case PRESIDIO -> BUSCAS_DO_PRESIDIO;
			case CIDADE -> BUSCAS_DA_CIDADE;
		};
	}

	/** O rumo do jogo (graus) que olha a frente do móvel de rumo 'r'. */
	static float graus(int r) {
		return ((r + 2) & 3) * 90f;
	}

	/** Os prédios da coisa numa caixa de 'busca' em volta de (px, pz): {a planta, o prédio}. */
	private static List<Object[]> predios(Rodovias r, Coisa c, int px, int pz, int busca) {
		List<Object[]> l = new ArrayList<>();
		switch (c.onde()) {
			case TERMINAL -> {
				for (IrNaDecoracao.NoPredio n : IrNaDecoracao.terminais(r, px, pz, busca)) {
					l.add(new Object[] {n.planta(), n.predio()});
				}
			}
			case PRESIDIO -> {
				for (com.devilsden.ruinas.presidio.PlantaDoPresidio pl : r.presidios().perto(px - busca, pz - busca, px + busca, pz + busca, 0)) {
					l.add(new Object[] {pl, pl.predio()});
				}
			}
			case CIDADE -> {
				List<Long> vistos = new ArrayList<>();
				for (Planta pl : r.plantasPerto(px - busca, pz - busca, px + busca, pz + busca)) {
					for (Predio p : pl.predios()) {
						if (c.tipo().test(p) && p.encosta(px - busca, pz - busca, px + busca, pz + busca, 0) && !vistos.contains(p.semente())) {
							vistos.add(p.semente());
							l.add(new Object[] {pl, p});
						}
					}
				}
			}
		}
		return l;
	}

	/** As coisas de 'coisa' na caixa de 'busca' em volta de (px, pz), da mais perto para a mais longe. */
	static List<Alvo> achar(Rodovias r, String coisa, int px, int pz, int busca) {
		Coisa c = COISAS.get(coisa);
		List<Alvo> l = new ArrayList<>();
		for (Object[] o : predios(r, c, px, pz, busca)) {
			Planta planta = (Planta) o[0];
			Predio p = (Predio) o[1];
			if (!c.tipo().test(p)) {
				continue;
			}
			Interiores.Mobiliado mob = Mobiliar.mobiliadoDoPredio(r, planta, p);
			String nome = p.tipo().name().toLowerCase(Locale.ROOT);
			if (coisa.equals("mancha")) {
				for (Interiores.Movel m : InterioresDaEmergencia.manchasNasBaias(r, planta, p)) {
					l.add(new Alvo(m.x() + 0.5, m.y(), m.z() + 0.5, 0f, String.format(Locale.ROOT, "mancha (v%d) no %s em (%d, %d, %d)", m.variante(), nome, m.x(), m.y(), m.z())));
				}
				continue;
			}
			boolean precisaDosComodos = c.comodo() != null || c.aCeuAberto() || coisa.equals("fila_do_ultimo_voo");
			Volume v = precisaDosComodos ? r.volume(p, planta.explosoes()) : null;
			List<Comodos.Comodo> comodos = precisaDosComodos ? Interiores.comodos(p, v) : List.of();
			if (c.peca() != null) {
				for (Interiores.Movel m : mob.moveis()) {
					if (!c.peca().test(m)) {
						continue;
					}
					if (c.aCeuAberto() && !emCeuAberto(p, comodos, m)) {
						continue;
					}
					if (c.comodo() != null && !noAmbiente(p, comodos, mob, m, c.comodo())) {
						continue;
					}
					double acima = m.mobilia().naParede() ? 1 : 0;
					l.add(new Alvo(m.x() + 0.5, m.y() + acima, m.z() + 0.5, graus(m.rumo()), String.format(Locale.ROOT, "%s (%s, v%d) no %s em (%d, %d, %d)", coisa,
							m.estado().name().toLowerCase(Locale.ROOT), m.variante(), nome, m.x(), (int) (m.y() + acima), m.z())));
				}
				continue;
			}
			for (int k = 0; k < comodos.size() && k < mob.ambientes().size(); k++) {
				Comodos.Comodo cm = comodos.get(k);
				boolean serve = coisa.equals("fila_do_ultimo_voo") ? k == mob.comodoDaCena() && mob.cena() == Interiores.Cena.FILA_DO_ULTIMO_VOO
						: mob.ambientes().get(k) == c.comodo() && (!c.aCeuAberto() || cm.aCeuAberto) && (!c.deCima() || cm.y > 1);
				if (!serve || cm.tamanho() < 6) {
					continue;
				}
				double sx = 0;
				double sz = 0;
				for (int i : cm.celulas) {
					sx += i % cm.largura + 0.5;
					sz += i / cm.largura + 0.5;
				}
				double mx = p.x0() + sx / cm.tamanho();
				double mz = p.z0() + sz / cm.tamanho();
				l.add(new Alvo(mx, p.piso() + cm.y, mz, 0f, String.format(Locale.ROOT, "%s (%d células) no %s em (%.0f, %d, %.0f)", coisa, cm.tamanho(), nome, mx,
						p.piso() + cm.y, mz)));
			}
		}
		l.sort(Comparator.comparingDouble(a -> Math.hypot(a.x() - px, a.z() - pz)));
		return l;
	}

	/** O móvel está num pedaço do saguão a céu aberto? */
	private static boolean emCeuAberto(Predio p, List<Comodos.Comodo> comodos, Interiores.Movel m) {
		for (Comodos.Comodo c : comodos) {
			if (c.aCeuAberto && m.y() == p.piso() + c.y && c.contem(m.x() - p.x0(), m.z() - p.z0())) {
				return true;
			}
		}
		return false;
	}

	/** O móvel está num cômodo do ambiente final 'a'? */
	private static boolean noAmbiente(Predio p, List<Comodos.Comodo> comodos, Interiores.Mobiliado mob, Interiores.Movel m, Ambiente a) {
		for (int k = 0; k < comodos.size() && k < mob.ambientes().size(); k++) {
			Comodos.Comodo c = comodos.get(k);
			if (mob.ambientes().get(k) == a && m.y() == p.piso() + c.y && c.contem(m.x() - p.x0(), m.z() - p.z0())) {
				return true;
			}
		}
		return false;
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		var ir = Commands.literal("ir");
		for (String coisa : COISAS.keySet()) {
			ir = ir.then(Commands.literal(coisa).then(IrNaColeta.camera(c -> ir(c, coisa))));
		}
		dispatcher.register(Commands.literal("dd").then(Commands.literal("publicos2a").then(ir)
				.then(Commands.literal("contar").then(Commands.argument("raio", IntegerArgumentType.integer(16, 8000)).executes(IrNosPublicos2A::contar)))
				.then(Commands.literal("vitrine").executes(IrNosPublicos2A::vitrine).then(Commands.literal("ver")
						.then(Commands.argument("fileira", IntegerArgumentType.integer(0, DA_VITRINE.length - 1)).executes(IrNosPublicos2A::ver))))));
	}

	/** Os alvos da primeira busca que tem o INDICE-ésimo, ou os da última (o "ir" e o Publicos2ANasBuscasTest). */
	static List<Alvo> nasBuscas(Rodovias r, String coisa, int px, int pz, int indice) {
		List<Alvo> l = List.of();
		for (int busca : buscas(coisa)) {
			l = achar(r, coisa, px, pz, busca);
			if (indice < l.size()) {
				break;
			}
		}
		return l;
	}

	private static int ir(CommandContext<CommandSourceStack> ctx, String coisa) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Rodovias r = Rodovias.de(jogador.serverLevel());
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		List<Alvo> l = nasBuscas(r, coisa, jogador.getBlockX(), jogador.getBlockZ(), indice);
		if (indice >= l.size()) {
			int[] b = buscas(coisa);
			String falha = "[dd] só há " + l.size() + " (" + coisa + ") a até " + b[b.length - 1] + " blocos";
			DevilsDenDev.LOGGER.info(falha);
			ctx.getSource().sendFailure(Component.literal(falha));
			return 0;
		}
		Alvo a = l.get(indice);
		return IrNaColeta.voar(ctx, jogador, new double[] {a.x(), a.y(), a.z()}, a.rumo(), a.texto(), "publicos2a " + coisa + " " + indice);
	}

	private static int contar(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		BlockPos centro = BlockPos.containing(fonte.getPosition());
		long inicio = System.nanoTime();
		Rodovias r = Rodovias.de(fonte.getLevel());
		Map<String, Integer> conta = new TreeMap<>();
		for (String coisa : COISAS.keySet()) {
			int n = achar(r, coisa, centro.getX(), centro.getZ(), raio).size();
			if (n > 0) {
				conta.put(coisa, n);
			}
		}
		String texto = String.format(Locale.ROOT, "[dd] publicos2a contar (raio %d): %s; %.1f s", raio, conta, (System.nanoTime() - inicio) / 1e9);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/** O passo entre as fileiras da vitrine (a câmera de cada uma a 6 blocos dela). */
	static final int PASSO = 7;
	private static int[] origem;
	private static final int[] COLUNAS = new int[24];

	/** As fileiras da vitrine: os blocos novos da 2A, o organizador de fila (as variantes) e a mesa de escritório (o rádio de base). */
	static final Mobilia[] DA_VITRINE = {Mobilia.MESA_DE_INTERROGATORIO, Mobilia.CENTRAL_DE_RADIO, Mobilia.MESA_DE_ESCRITORIO, Mobilia.QUADRO_DE_INVESTIGACAO,
			Mobilia.RISCOS_NA_PAREDE, Mobilia.EPI_DE_PRONTIDAO, Mobilia.ROUPA_DE_PROTECAO_QUIMICA, Mobilia.MANCHA_NA_BAIA, Mobilia.ESTEIRA_DE_BAGAGEM,
			Mobilia.ESTEIRA_DE_RAIO_X, Mobilia.BANDEJAS_DA_REVISTA, Mobilia.PORTICO_DETECTOR, Mobilia.BALCAO_DO_PORTAO, Mobilia.PAINEL_DE_PALHETAS,
			Mobilia.MONITOR_DE_VOO, Mobilia.PLACA_DE_PICTOGRAMA, Mobilia.CARRINHO_DE_BAGAGEM, Mobilia.ORGANIZADOR_DE_FILA};

	/**
	 * A VITRINE DA 2A: o tablado de concreto com uma fileira por bloco (a 1ª em z + 4, uma a cada PASSO), cada variante inteira e, depois, o
	 * gasto e o tombado; o de parede com a parede atrás; o pendurado com o teto em cima (a 3 do chão); o de parede no alto com a parede atrás
	 * (a 2 do chão); o de dois blocos com as duas metades. Na mesa de escritório, só o 7º desenho (o rádio de base).
	 */
	private static int vitrine(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = jogador.serverLevel();
		int x0 = jogador.getBlockX() - 7;
		int y = jogador.getBlockY();
		int z0 = jogador.getBlockZ() + 4;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int x = x0 - 2; x <= x0 + 36; x++) {
			for (int z = z0 - 2; z <= z0 + (DA_VITRINE.length - 1) * PASSO + 3; z++) {
				level.setBlock(pos.set(x, y - 1, z), Blocks.GRAY_CONCRETE.defaultBlockState(), 2);
				for (int dy = 0; dy < 5; dy++) {
					level.setBlock(pos.set(x, y + dy, z), Blocks.AIR.defaultBlockState(), 2);
				}
			}
		}
		for (int linha = 0; linha < DA_VITRINE.length; linha++) {
			Mobilia m = DA_VITRINE[linha];
			int z = z0 + linha * PASSO;
			int coluna = 0;
			List<Object[]> postos = new ArrayList<>();
			for (int v = m == Mobilia.MESA_DE_ESCRITORIO ? 6 : 0; v < m.variantes(); v++) {
				postos.add(new Object[] {Mobilia.Estado.INTEIRO, v});
			}
			postos.add(new Object[] {Mobilia.Estado.GASTO, m == Mobilia.MESA_DE_ESCRITORIO ? 6 : 0});
			if (m.tomba) {
				postos.add(new Object[] {Mobilia.Estado.TOMBADO, 0});
			}
			for (Object[] p : postos) {
				int x = x0 + coluna * 2;
				coluna++;
				Mobilia.Estado e = (Mobilia.Estado) p[0];
				int v = (Integer) p[1];
				BlockState s = BlocosDaDecoracao.bloco(m).estado(0, e, v);
				if (m.naParede()) {
					level.setBlock(pos.set(x, y + 1, z + 1), Blocks.WHITE_CONCRETE.defaultBlockState(), 2);
					level.setBlock(pos.set(x, y + 1, z), s, 2);
				} else if (m.noTeto() && e != Mobilia.Estado.TOMBADO && m.naParedeNaVariante(v)) {
					level.setBlock(pos.set(x, y + 2, z + 1), Blocks.WHITE_CONCRETE.defaultBlockState(), 2);
					level.setBlock(pos.set(x, y + 2, z), s, 2);
				} else if (m.noTeto() && e != Mobilia.Estado.TOMBADO) {
					level.setBlock(pos.set(x, y + 3, z), Blocks.WHITE_CONCRETE.defaultBlockState(), 2);
					level.setBlock(pos.set(x, y + 2, z), s, 2);
				} else if (m.duplo()) {
					level.setBlock(pos.set(x, y, z + 1), s.setValue(BlocoMovelDuplo.PARTE, BlocoMovelDuplo.Parte.CABECEIRA), 2);
					level.setBlock(pos.set(x, y, z), s.setValue(BlocoMovelDuplo.PARTE, BlocoMovelDuplo.Parte.PES), 2);
				} else {
					level.setBlock(pos.set(x, y, z), s, 2);
				}
			}
			COLUNAS[linha] = coluna;
		}
		origem = new int[] {x0, y, z0};
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(level, x0 + 10.5, y + 24, z0 - 14, 0, 45);
		ctx.getSource().sendSuccess(() -> Component.literal("[dd] publicos2a vitrine: os blocos da 2A, as variantes e os estados"), false);
		return 1;
	}

	/** A câmera de frente para a fileira N da última vitrine: a 6 blocos, o olho 2 acima do tablado, centrada nas colunas dela. */
	private static int ver(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		if (origem == null) {
			ctx.getSource().sendFailure(Component.literal("[dd] publicos2a vitrine ver: faça a vitrine antes"));
			return 0;
		}
		int linha = IntegerArgumentType.getInteger(ctx, "fileira");
		double x = origem[0] + COLUNAS[linha] - 1 + 0.5;
		double z = origem[2] + linha * PASSO - 6 - (COLUNAS[linha] > 10 ? 3 : 0);
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), x, origem[1] + 0.6, z, 0, 8);
		String texto = String.format(Locale.ROOT, "[dd] publicos2a vitrine ver %d: %s, %d colunas", linha, DA_VITRINE[linha].id(), COLUNAS[linha]);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
