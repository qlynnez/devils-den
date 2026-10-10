package com.devilsden.dev;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import com.devilsden.carros.Avioes;
import com.devilsden.carros.Quedas;
import com.devilsden.carros.Trens;
import com.devilsden.carros.bloco.BlocoCarro;
import com.devilsden.carros.bloco.BlocoMiudo;
import com.devilsden.carros.bloco.ParteDoCarro;
import com.devilsden.ruinas.estrada.QuedasDoMundo;
import com.devilsden.ruinas.estrada.QuedasDoMundo.Onde;
import com.devilsden.ruinas.estrada.QuedasDoMundo.Queda;
import com.devilsden.ruinas.estrada.QuedasDoMundo.Tipo;
import com.devilsden.ruinas.estrada.Rodovias;
import com.google.gson.GsonBuilder;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * A câmera e a contagem das QUEDAS DE AVIÃO FORA DOS AEROPORTOS (M4A2f, 09/10/2026; QuedasDoMundo, das Ruínas, e Quedas, do mod Carros),
 * debaixo de {@code /dd aviao} (ao lado das cenas dos aeroportos, IrNoAviao):
 * <pre>
 * /dd aviao ir CENA INDICE VISTA DIST ALT   a câmera a DIST blocos do destroço principal da queda (a INDICE-ésima mais perto da CENA),
 *                                           ALT acima do chão dele, olhando para ele
 * </pre>
 * <pre>
 * /dd aviao quedas RAIO NOME [corte]        as quedas SORTEADAS a até RAIO blocos (até 64.000), pela conta: só o chão cru, sem gerar
 *                                           terreno nem as cenas do mod Carros; em saida/NOME/quedas_sorteadas.json, por porte, por tipo
 *                                           e por lugar (a H1, a H2), as sorteadas, as achadas, as sem lugar e os motivos; com "corte",
 *                                           o corte e o aterro de cada achada nas células do gerador (o piso e o teto de cada coluna,
 *                                           do assento, da volta e do campo, contra o teto da regra de cada um: 4, 6 e 3)
 * </pre>
 * CENA: queda (H1: na linha de aproximação ou de decolagem de um aeroporto), ermo (H2: no ermo, longe de tudo), campo (o tipo QUEDA: o
 * campo de destroços inteiro), barriga, cravado (o nariz cravado no buraco), cauda_de_pe (o que caiu do céu), desde a integração do
 * M4A2f e g (09/10/2026) queimada (qualquer queda com fogo: o chão queimado; o fogo dos aeroportos é o "fogo" do IrNoAviao) e, desde a
 * regra dos assentos (09/10/2026), jato (o jato regional, o médio e o largo: os aviões grandes que caem fora do aeroporto) e, desde a
 * revisão do mesmo dia, jato_ermo (o jato do ermo, a H2: no roteiro, a queda de jato de um lugar nunca é a H1 do outro). VISTA,
 * em volta do destroço principal, pela direção da queda: lado, outro_lado, frente, tras, diagonal, diagonal_tras e cima. Procura as
 * quedas a até 8.000 blocos e, se não acha, a até 32.000 (a primeira vez, a conta dos sítios e das quedas: uns segundos). O {@code /dd aviao contar}
 * junta a contagem daqui (contagem: as quedas a até RAIO, os tipos, os portes, o fogo, o avião de cada uma, as seções, as peças, os
 * miúdos, os montes, as recusas, os motivos dos lugares recusados, o corte e o aterro de cada uma e, nos chunks já carregados, o chão
 * do mundo contra o da conta).
 */
final class IrNaQueda {
	private static final List<String> CENAS = List.of("queda", "ermo", "campo", "barriga", "cravado", "cauda_de_pe", "queimada", "jato", "jato_ermo");
	private static final List<String> VISTAS = List.of("lado", "outro_lado", "frente", "tras", "diagonal", "diagonal_tras", "cima");
	/** O /dd aviao quedas: o maior raio (a caixa de 128.000 × 128.000, ~16.000 km²: ~240 células do ermo e ~38 aeroportos). */
	private static final int RAIO_MAXIMO = 64000;
	/**
	 * A câmera do "ir" fica abaixo das nuvens (09/10/2026: na 1.20.1, DimensionSpecialEffects.OverworldEffects.CLOUD_LEVEL = 192; de cima
	 * delas, a foto só mostra as nuvens): o pé no máximo aqui, o olho a 1,62 acima. ⛑ 09/10/2026, a revisão: por causa das nuvens, nunca a
	 * menos de ACIMA_DO_ALVO do alvo (o chão do destroço + 2): com o chão do destroço em y 186 ou mais (uma queda num morro alto), a câmera
	 * ficava no chão ou dentro dele; agora fica acima das nuvens, e o chat diz.
	 */
	static final double ABAIXO_DAS_NUVENS = 188;
	static final double ACIMA_DO_ALVO = 3;

	/** Uma queda achada e a distância até quem chamou. */
	private record Achada(Queda queda, double distancia) {
	}

	private IrNaQueda() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		LiteralArgumentBuilder<CommandSourceStack> ir = Commands.literal("ir");
		for (String cena : CENAS) {
			ir.then(Commands.literal(cena).then(Commands.argument("indice", IntegerArgumentType.integer(0, 500))
					.then(Commands.argument("vista", StringArgumentType.word()).then(Commands.argument("distancia", IntegerArgumentType.integer(0, 600))
							.then(Commands.argument("altura", IntegerArgumentType.integer(-20, 400)).executes(c -> ir(c, cena)))))));
		}
		// as quedas sorteadas de uma caixa grande, sem visitar (09/10/2026: a medida da regra dos assentos no jogo)
		LiteralArgumentBuilder<CommandSourceStack> quedas = Commands.literal("quedas").then(Commands.argument("raio", IntegerArgumentType.integer(64, RAIO_MAXIMO))
				.then(Commands.argument("nome", StringArgumentType.word()).executes(c -> quedas(c, false)).then(Commands.literal("corte").executes(c -> quedas(c, true)))));
		dispatcher.register(Commands.literal("dd").then(Commands.literal("aviao").then(ir).then(quedas)));
	}

	/** A queda serve à cena pedida? */
	static boolean serve(Queda q, String cena) {
		return switch (cena) {
			case "queda" -> q.onde() == Onde.APROXIMACAO;
			case "ermo" -> q.onde() == Onde.ERMO;
			case "campo" -> q.tipo() == Tipo.QUEDA;
			case "barriga" -> q.tipo() == Tipo.BARRIGA;
			case "cravado" -> q.tipo() == Tipo.NARIZ;
			case "queimada" -> q.raioDoFogo() > 0;
			case "jato" -> q.porte().startsWith("jato_");
			case "jato_ermo" -> q.onde() == Onde.ERMO && q.porte().startsWith("jato_");
			default -> q.tipo() == Tipo.CAUDA;
		};
	}

	private static List<Achada> achar(Rodovias r, String cena, int px, int pz, int raio) {
		List<Achada> saida = new ArrayList<>();
		for (Queda q : r.quedas().perto(px - raio, pz - raio, px + raio, pz + raio, 0)) {
			double[] p = q.principal();
			double d = Math.hypot(p[0] - px, p[1] - pz);
			if (serve(q, cena) && d <= raio) {
				saida.add(new Achada(q, d));
			}
		}
		saida.sort((a, b) -> Double.compare(a.distancia(), b.distancia()));
		return saida;
	}

	private static int ir(CommandContext<CommandSourceStack> ctx, String cena) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Rodovias rodovias = Rodovias.de(jogador.serverLevel());
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		String vista = StringArgumentType.getString(ctx, "vista");
		if (!VISTAS.contains(vista)) {
			ctx.getSource().sendFailure(Component.literal("[dd] a vista vai de: " + String.join(", ", VISTAS)));
			return 0;
		}
		int px = jogador.getBlockX();
		int pz = jogador.getBlockZ();
		List<Achada> achadas = achar(rodovias, cena, px, pz, 8000);
		if (achadas.size() <= indice) {
			achadas = achar(rodovias, cena, px, pz, 32000);
		}
		if (achadas.size() <= indice) {
			String falha = "[dd] só há " + achadas.size() + " quedas (" + cena + ") a até 32000 blocos";
			DevilsDenDev.LOGGER.info(falha);
			ctx.getSource().sendFailure(Component.literal(falha));
			return 0;
		}
		Achada ac = achadas.get(indice);
		Queda q = ac.queda();
		double[] p = q.principal();
		double[] f = q.direcao();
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
		double alvoY = q.alvoLiso((int) Math.floor(p[0]), (int) Math.floor(p[1])) + 2;
		double camX = p[0] + para[0] * distancia;
		double camZ = p[1] + para[1] * distancia;
		double pedida = alvoY + IntegerArgumentType.getInteger(ctx, "altura");
		double camY = camera(pedida, alvoY);
		double horizontal = Math.hypot(p[0] - camX, p[1] - camZ);
		float rumo = Trens.rumo(f[0], f[1]);
		float pitch = vista.equals("cima") ? 89.9F : (float) Math.toDegrees(Math.atan2(camY + 1.62 - alvoY, Math.max(0.01, horizontal)));
		float yaw = vista.equals("cima") ? rumo : (float) Math.toDegrees(Math.atan2(-(p[0] - camX), p[1] - camZ));
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), camX, camY, camZ, yaw, pitch);
		Avioes.Aviao a = Quedas.daQueda(q, rodovias).aviao();
		String aviao = a == null ? "o avião não coube" : String.format(Locale.ROOT, "%s de %d tonéis, D%d, %s, o esquema %s, a ferrugem %d", a.familia(),
				a.toneis(), a.grau(), a.jeito(), a.esquema(), a.ferrugem());
		String texto = String.format(Locale.ROOT, "[dd] queda (%s) %d: %s %s, %s, o caminho de %.0f%s; %s; em (%.0f, %.0f), o chão em %.0f, %.0f blocos daqui%s",
				cena, indice, q.onde(), q.tipo(), q.porte(), q.comprimento(), q.raioDoFogo() > 0 ? ", com fogo de " + Math.round(q.raioDoFogo()) : "", aviao, p[0],
				p[1], alvoY - 2, ac.distancia(), camY < pedida ? String.format(Locale.ROOT, "; a câmera desceu de %.0f para %.0f (as nuvens)", pedida, camY)
						: camY > ABAIXO_DAS_NUVENS ? String.format(Locale.ROOT, "; o chão alto: a câmera em %.0f, acima das nuvens (y 192)", camY) : "");
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/**
	 * O y da câmera (o pé) para a altura 'pedida' e o alvo (o chão do destroço + 2): a pedida, mas abaixo das nuvens (ABAIXO_DAS_NUVENS) se
	 * ela passaria delas, e nunca, por causa das nuvens, a menos de ACIMA_DO_ALVO do alvo (o chão alto: a câmera fica acima das nuvens).
	 */
	static double camera(double pedida, double alvoY) {
		return pedida <= ABAIXO_DAS_NUVENS ? pedida : Math.max(ABAIXO_DAS_NUVENS, Math.min(pedida, alvoY + ACIMA_DO_ALVO));
	}

	/**
	 * A CONTAGEM das quedas a até 'raio' de 'centro' (para o /dd aviao contar): cada queda (onde, o tipo, o porte, o caminho, o fogo, o
	 * avião, as seções, as peças, os miúdos, os montes, as recusas, o custo), os totais e os motivos dos lugares recusados
	 * (QuedasDoMundo.motivos: o jogo todo). Duas medidas do chão, diferentes:
	 * - o "corte_aterro" (em toda queda, carregada ou não): o quanto a superfície planejada se afasta do chão cru do gerador nas colunas
	 *   do chão da queda, pelos cantos das células de 4 do gerador (QuedasDoMundo.corteNasCelulas, desde a revisão de 09/10/2026; antes, a
	 *   cada 4 fora dos cantos): o "maior_nos_cantos" (um piso: o maior medido) e o "teto_por_coluna" (o chão de cada coluna fica entre os
	 *   4 cantos da célula dela), desde a segunda medida do jogo (09/10/2026) também de cada pedaço, o "assento", a "volta" e o "campo"
	 *   (cada um com o teto da regra: 4, 6 e 3), a média nos cantos, os cantos e as medidas do chão cru: o tamanho da terraplenagem, o
	 *   degrau ou o morro cortado debaixo dos destroços;
	 * - o "chao_no_mundo" (só nos chunks carregados): as colunas do núcleo, a cada 3, com o topo de terra do mundo diferente do topo da
	 *   conta, fora das células dos montes. Só confere que o mundo bate com a conta (o ChaoDaQueda escreveu o que o mod Carros lê); não
	 *   mede o corte nem o aterro.
	 * E o custo do teto do campo no jogo (a revisão de 09/10/2026): as "medidas_do_chao_cru_do_campo" são as que a queda já tinha pedido
	 * ANTES do comando (o ChaoDaQueda nos chunks gerados e o plano das cenas do mod Carros), lidas antes de o comando montar o plano e
	 * medir o corte; as "medidas_do_chao_cru_do_plano_agora", as do plano montado pelo comando (0 se o jogo já o tinha pedido), e as do
	 * corte ficam no "corte_aterro".
	 */
	static Map<String, Object> contagem(ServerLevel level, Rodovias r, BlockPos centro, int raio) {
		Map<String, Object> json = new LinkedHashMap<>();
		Map<String, Integer> porTipo = new TreeMap<>();
		Map<String, Integer> porPorte = new TreeMap<>();
		List<Map<String, Object>> lista = new ArrayList<>();
		int conferidas = 0;
		int diferentes = 0;
		int secoes = 0;
		int pecas = 0;
		int miudos = 0;
		int montes = 0;
		int avioes = 0;
		Cortes cortes = new Cortes();
		for (Queda q : r.quedas().perto(centro.getX() - raio, centro.getZ() - raio, centro.getX() + raio, centro.getZ() + raio, 0)) {
			// as medidas do chão cru que o JOGO já pediu (antes do plano e do corte daqui, que medem também)
			long jaPedidas = q.medidasDoCampo();
			Quedas.Plano pl = Quedas.daQueda(q, r);
			long doPlanoAgora = q.medidasDoCampo() - jaPedidas;
			porTipo.merge(q.onde() + "_" + q.tipo(), 1, Integer::sum);
			porPorte.merge(q.porte(), 1, Integer::sum);
			Map<String, Object> m = new LinkedHashMap<>();
			double[] p = q.principal();
			m.put("onde", q.onde().name().toLowerCase(Locale.ROOT));
			m.put("tipo", q.tipo().name().toLowerCase(Locale.ROOT));
			m.put("porte", q.porte());
			m.put("principal", Map.of("x", Math.round(p[0]), "z", Math.round(p[1])));
			m.put("caminho", Math.round(q.comprimento()));
			m.put("fogo", Math.round(q.raioDoFogo() * 10) / 10.0);
			if (q.inclinacao() > 0) {
				m.put("inclinacao_do_nariz", Math.round(q.inclinacao() * 10) / 10.0);
			}
			Avioes.Aviao a = pl.aviao();
			if (a != null) {
				avioes++;
				m.put("aviao", a.familia() + "_" + a.toneis() + " D" + a.grau() + " " + a.jeito() + " " + a.esquema());
			}
			m.put("secoes", pl.avioes().secoes().size());
			m.put("pecas", pl.avioes().pecas().size());
			m.put("miudos", pl.avioes().miudos().size());
			m.put("montes", pl.montes().size());
			m.put("recusas", pl.avioes().recusas());
			m.put("ms", Math.round(pl.avioes().ms() * 10) / 10.0);
			secoes += pl.avioes().secoes().size();
			pecas += pl.avioes().pecas().size();
			miudos += pl.avioes().miudos().size();
			montes += pl.montes().size();
			// o corte e o aterro: a superfície planejada contra o chão cru do gerador nos cantos das células (a conta, sem o mundo)
			QuedasDoMundo.CorteDoChao ca = r.quedas().corteNasCelulas(q);
			m.put("corte_aterro", corte(ca));
			m.put("medidas_do_chao_cru_do_campo", jaPedidas);
			m.put("medidas_do_chao_cru_do_plano_agora", doPlanoAgora);
			cortes.somar(ca);
			// o chão do mundo contra o da conta, nos chunks carregados (só confere a escrita: não mede o corte nem o aterro)
			Set<Long> dosMontes = new HashSet<>();
			for (Quedas.Monte k : pl.montes()) {
				dosMontes.add(BlockPos.asLong(k.x(), 0, k.z()));
			}
			int[] c = q.caixa();
			int aqui = 0;
			int erradas = 0;
			for (int x = c[0]; x <= c[2]; x += 3) {
				for (int z = c[1]; z <= c[3]; z += 3) {
					Integer t = q.topo(x, z);
					if (t == null || dosMontes.contains(BlockPos.asLong(x, 0, z)) || !level.hasChunk(x >> 4, z >> 4)) {
						continue;
					}
					aqui++;
					erradas += topoNoMundo(level, x, z) != t ? 1 : 0;
				}
			}
			if (aqui > 0) {
				m.put("chao_no_mundo", Map.of("colunas", aqui, "diferentes", erradas));
			}
			conferidas += aqui;
			diferentes += erradas;
			lista.add(m);
		}
		json.put("quedas", lista.size());
		json.put("avioes_que_couberam", avioes);
		json.put("por_tipo", porTipo);
		json.put("por_porte", porPorte);
		json.put("secoes", secoes);
		json.put("pecas", pecas);
		json.put("miudos", miudos);
		json.put("montes", montes);
		double km2 = 4.0 * raio * raio / 1e6;
		json.put("km2_por_queda_no_ermo", Math.round(km2 / Math.max(1, porTipo.entrySet().stream().filter(e -> e.getKey().startsWith("ERMO"))
				.mapToInt(Map.Entry::getValue).sum())));
		json.put("corte_aterro", cortes.json());
		json.put("chao_no_mundo", Map.of("colunas", conferidas, "diferentes", diferentes));
		json.put("motivos", r.quedas().motivos());
		// desde 09/10/2026: as SORTEADAS da mesma caixa, por porte e por tipo (as achadas e as sem lugar, os motivos de cada uma: o
		// /dd aviao quedas, sem a lista)
		Map<String, Object> sorteadas = sorteadas(r, centro, raio, false);
		sorteadas.remove("lista");
		json.put("sorteadas_na_caixa", sorteadas);
		json.put("lista", lista);
		return json;
	}

	/**
	 * O topo do chão na coluna, no mundo: desce do mais alto pulando o ar, as plantas, os pedaços dos veículos (o avião, as peças) e os
	 * blocos miúdos.
	 */
	static int topoNoMundo(ServerLevel level, int x, int z) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
		while (y > level.getMinBuildHeight()) {
			BlockState s = level.getBlockState(pos.set(x, y, z));
			boolean pula = s.isAir() || s.canBeReplaced() || s.getBlock() instanceof ParteDoCarro || s.getBlock() instanceof BlocoCarro
					|| s.getBlock() instanceof BlocoMiudo;
			if (!pula) {
				return y;
			}
			y--;
		}
		return y;
	}

	/**
	 * AS QUEDAS SORTEADAS DE UMA CAIXA, por porte e por tipo (09/10/2026; o /dd aviao quedas e a parte "sorteadas_na_caixa" do /dd aviao
	 * contar): a H1 de cada aeroporto com o meio do sítio na caixa de 'raio' em volta de 'centro', e a H2 de cada célula do ermo com o meio
	 * nela (QuedasDoMundo.sorteadasNaCaixa: só a conta e o chão cru; nada do mundo, nenhum chunk gerado, nenhuma cena do mod Carros). De
	 * cada porte, de cada tipo e de cada lugar (a H1, a H2): as sorteadas, as achadas, as sem lugar e os motivos dos lugares recusados
	 * (cada tentativa, pelo nome: o "chao_assento", o "chao_volta", o "chao_degrau", a "rodovia", o "vulcao"...); a lista de cada uma (onde,
	 * o tipo, o porte, achada ou não, o meio do sítio ou da célula, o destroço principal, as tentativas e os motivos) e, com 'comCorte', o
	 * corte e o aterro de cada achada nas células do gerador (QuedasDoMundo.corteNasCelulas: o piso e o teto de cada coluna, desde a
	 * segunda medida do jogo de 09/10/2026 de cada pedaço do chão, o assento, a volta e o campo; uma medida a cada ~15 colunas do chão;
	 * antes da revisão de 09/10/2026, a cada 8, só um piso). O custo é o do chão cru (~2 ms cada medida): o tempo vai no "tempo_ms".
	 */
	static Map<String, Object> sorteadas(Rodovias r, BlockPos centro, int raio, boolean comCorte) {
		long t0 = System.nanoTime();
		List<QuedasDoMundo.Sorteada> todas = r.quedas().sorteadasNaCaixa(centro.getX() - raio, centro.getZ() - raio, centro.getX() + raio,
				centro.getZ() + raio);
		long tConta = System.nanoTime();
		Map<String, Map<String, Object>> porPorte = new TreeMap<>();
		Map<String, Map<String, Object>> porTipo = new TreeMap<>();
		Map<String, Map<String, Object>> porOnde = new TreeMap<>();
		Map<String, Object> total = novaConta();
		List<Map<String, Object>> lista = new ArrayList<>();
		Cortes cortes = new Cortes();
		for (QuedasDoMundo.Sorteada so : todas) {
			for (Map<String, Object> c : List.of(porPorte.computeIfAbsent(so.porte(), k -> novaConta()),
					porTipo.computeIfAbsent(so.tipo().name().toLowerCase(Locale.ROOT), k -> novaConta()),
					porOnde.computeIfAbsent(so.onde().name().toLowerCase(Locale.ROOT), k -> novaConta()), total)) {
				somar(c, so);
			}
			Map<String, Object> m = new LinkedHashMap<>();
			m.put("onde", so.onde().name().toLowerCase(Locale.ROOT));
			m.put("tipo", so.tipo().name().toLowerCase(Locale.ROOT));
			m.put("porte", so.porte());
			m.put("achada", so.achada());
			m.put(so.onde() == Onde.ERMO ? "meio_da_celula" : "meio_do_aeroporto", Map.of("x", so.x(), "z", so.z()));
			m.put("tentativas", so.recusas().size() + (so.achada() ? 1 : 0));
			Map<String, Integer> recusas = new TreeMap<>();
			so.recusas().forEach(k -> recusas.merge(k, 1, Integer::sum));
			m.put("recusas", recusas);
			if (so.achada()) {
				Queda q = so.queda();
				double[] p = q.principal();
				m.put("principal", Map.of("x", Math.round(p[0]), "z", Math.round(p[1])));
				m.put("caminho", Math.round(q.comprimento()));
				m.put("fogo", Math.round(q.raioDoFogo() * 10) / 10.0);
				if (q.assento() != null) {
					// o raio de antes e, desde o contorno irregular (09/10/2026), a beira e a volta de cada ângulo: o menor e o maior
					double[] fx = q.assento().faixas();
					m.put("assento", Map.of("raio", Math.round(q.assento().raio()), "nivel", q.assento().nivel(), "beira",
							List.of(Math.round(fx[0] * 10) / 10.0, Math.round(fx[1] * 10) / 10.0), "volta",
							List.of(Math.round(fx[2] * 10) / 10.0, Math.round(fx[3] * 10) / 10.0)));
				}
				if (comCorte) {
					QuedasDoMundo.CorteDoChao ca = r.quedas().corteNasCelulas(q);
					m.put("corte_aterro", corte(ca));
					cortes.somar(ca);
				}
			}
			lista.add(m);
		}
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("centro", Map.of("x", centro.getX(), "z", centro.getZ()));
		json.put("raio", raio);
		json.put("km2", Math.round(4.0 * raio * raio / 1e6));
		json.put("regra", r.quedas().regra());
		json.put("total", total);
		json.put("por_porte", porPorte);
		json.put("por_tipo", porTipo);
		json.put("por_onde", porOnde);
		int achadasNoErmo = porOnde.containsKey("ermo") ? (int) porOnde.get("ermo").get("achadas") : 0;
		json.put("km2_por_queda_achada_no_ermo", achadasNoErmo == 0 ? 0 : Math.round(4.0 * raio * raio / 1e6 / achadasNoErmo));
		if (comCorte) {
			json.put("corte_aterro", cortes.json());
		}
		json.put("tempo_ms", Map.of("a_conta", (tConta - t0) / 1_000_000, "o_corte", (System.nanoTime() - tConta) / 1_000_000));
		json.put("motivos_no_jogo_todo", r.quedas().motivos());
		json.put("lista", lista);
		return json;
	}

	/**
	 * O corte e o aterro de uma queda pelo QuedasDoMundo.corteNasCelulas: o "maior_nos_cantos" (um PISO do maior de cada coluna: o maior
	 * medido, nos cantos das células que ficam no chão da queda), o "teto_por_coluna" (o TETO: o chão de cada coluna fica entre os 4 cantos
	 * da célula dela, a menos de uma caverna que abre na superfície) e, desde a segunda medida do jogo (09/10/2026), os dois de cada pedaço
	 * do chão, o "assento", a "volta" e o "campo" (o resto do núcleo e a borda), com o teto da regra de cada um (o "teto_da_regra": 4, 6
	 * e 3); a média nos cantos, os cantos e as medidas do chão cru que o corte pediu.
	 */
	private static Map<String, Object> corte(QuedasDoMundo.CorteDoChao ca) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("maior_nos_cantos", ca.pisoMaior());
		m.put("teto_por_coluna", ca.tetoMaior());
		for (int k = 0; k < QuedasDoMundo.CorteDoChao.PEDACOS.length; k++) {
			m.put(QuedasDoMundo.CorteDoChao.PEDACOS[k], pedaco(ca.piso()[k], ca.teto()[k], k));
		}
		m.put("media_nos_cantos", Math.round(ca.media() * 100) / 100.0);
		m.put("cantos", ca.cantos());
		m.put("medidas_do_chao_cru", ca.medidas());
		return m;
	}

	/** Um pedaço do chão no corte e no aterro: o piso, o teto e o teto da regra. */
	private static Map<String, Object> pedaco(int piso, int teto, int k) {
		Map<String, Object> p = new LinkedHashMap<>();
		p.put("maior_nos_cantos", piso);
		p.put("teto_por_coluna", teto);
		p.put("teto_da_regra", QuedasDoMundo.CorteDoChao.tetoDaRegra(k));
		return p;
	}

	/** O corte e o aterro de várias quedas juntas (a caixa, a contagem): o maior de cada pedaço, a média nos cantos e as medidas. */
	private static final class Cortes {
		private final int[] piso = new int[3];
		private final int[] teto = new int[3];
		private double soma;
		private int cantos;
		private long medidas;

		void somar(QuedasDoMundo.CorteDoChao ca) {
			for (int k = 0; k < 3; k++) {
				this.piso[k] = Math.max(this.piso[k], ca.piso()[k]);
				this.teto[k] = Math.max(this.teto[k], ca.teto()[k]);
			}
			this.soma += ca.media() * ca.cantos();
			this.cantos += ca.cantos();
			this.medidas += ca.medidas();
		}

		Map<String, Object> json() {
			Map<String, Object> m = new LinkedHashMap<>();
			m.put("maior_nos_cantos", Math.max(Math.max(this.piso[0], this.piso[1]), this.piso[2]));
			m.put("teto_por_coluna", Math.max(Math.max(this.teto[0], this.teto[1]), this.teto[2]));
			for (int k = 0; k < 3; k++) {
				m.put(QuedasDoMundo.CorteDoChao.PEDACOS[k], pedaco(this.piso[k], this.teto[k], k));
			}
			m.put("media_nos_cantos", this.cantos == 0 ? 0 : Math.round(this.soma / this.cantos * 100) / 100.0);
			m.put("cantos", this.cantos);
			m.put("medidas_do_chao_cru", this.medidas);
			return m;
		}
	}

	/**
	 * "o assento 4 e 4 (a regra, até 4), a volta 4 e 5 (até 6), o campo 2 e 3 (até 3)": de cada pedaço, o maior nos cantos (o piso) e o
	 * teto por coluna, e o teto da regra, numa linha (o chat).
	 */
	@SuppressWarnings("unchecked")
	static String tetosDe(Object corte) {
		StringBuilder t = new StringBuilder();
		String[] artigos = {"o", "a", "o"};
		for (int k = 0; k < QuedasDoMundo.CorteDoChao.PEDACOS.length; k++) {
			Map<String, Object> p = (Map<String, Object>) ((Map<String, Object>) corte).get(QuedasDoMundo.CorteDoChao.PEDACOS[k]);
			t.append(k == 0 ? "" : ", ").append(artigos[k]).append(' ').append(QuedasDoMundo.CorteDoChao.PEDACOS[k]).append(' ')
					.append(p.get("maior_nos_cantos")).append(" e ").append(p.get("teto_por_coluna")).append(k == 0 ? " (a regra, até " : " (até ")
					.append(p.get("teto_da_regra")).append(')');
		}
		return t.toString();
	}

	/** Uma conta vazia: as sorteadas, as achadas, as sem lugar e os motivos dos lugares recusados. */
	private static Map<String, Object> novaConta() {
		Map<String, Object> c = new LinkedHashMap<>();
		c.put("sorteadas", 0);
		c.put("achadas", 0);
		c.put("sem_lugar", 0);
		c.put("recusas", new TreeMap<String, Integer>());
		return c;
	}

	@SuppressWarnings("unchecked")
	private static void somar(Map<String, Object> c, QuedasDoMundo.Sorteada so) {
		c.merge("sorteadas", 1, (a, b) -> (int) a + (int) b);
		c.merge(so.achada() ? "achadas" : "sem_lugar", 1, (a, b) -> (int) a + (int) b);
		Map<String, Integer> recusas = (Map<String, Integer>) c.get("recusas");
		so.recusas().forEach(k -> recusas.merge(k, 1, Integer::sum));
	}

	/** "o teco_teco 3/4, ...": as achadas e as sorteadas de cada chave, numa linha. */
	@SuppressWarnings("unchecked")
	static String achadasDe(Object porChave) {
		StringBuilder t = new StringBuilder();
		((Map<String, Map<String, Object>>) porChave).forEach((k, c) -> t.append(k).append(' ').append(c.get("achadas")).append('/').append(c.get("sorteadas"))
				.append(", "));
		return t.length() == 0 ? "nenhuma" : t.substring(0, t.length() - 2);
	}

	/** O /dd aviao quedas RAIO NOME [corte]: as sorteadas da caixa em saida/NOME/quedas_sorteadas.json e o resumo no chat. */
	private static int quedas(CommandContext<CommandSourceStack> ctx, boolean comCorte) {
		CommandSourceStack fonte = ctx.getSource();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		String nome = StringArgumentType.getString(ctx, "nome");
		Rodovias rodovias = Rodovias.de(fonte.getLevel());
		BlockPos centro = BlockPos.containing(fonte.getPosition());
		long inicio = System.nanoTime();
		Map<String, Object> json = sorteadas(rodovias, centro, raio, comCorte);
		try {
			Path pasta = fonte.getServer().getServerDirectory().toPath().resolve("saida").resolve(nome);
			Files.createDirectories(pasta);
			Files.writeString(pasta.resolve("quedas_sorteadas.json"), new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(json),
					StandardCharsets.UTF_8);
		} catch (IOException e) {
			fonte.sendFailure(Component.literal("[dd] não deu para gravar: " + e));
			return 0;
		}
		Map<?, ?> total = (Map<?, ?>) json.get("total");
		// com o corte, o teto de cada pedaço do chão contra o da regra (desde a segunda medida do jogo, 09/10/2026)
		String corte = comCorte ? "; o corte ou aterro de cada pedaço (o maior nos cantos e o teto por coluna): " + tetosDe(json.get("corte_aterro")) : "";
		String texto = String.format(Locale.ROOT, "[dd] aviao quedas '%s' (raio %d, a regra %s): %s sorteadas, %s achadas, %s sem lugar; por porte %s; por tipo %s;"
				+ " por lugar %s; os motivos %s%s; %.1f s", nome, raio, json.get("regra"), total.get("sorteadas"), total.get("achadas"), total.get("sem_lugar"),
				achadasDe(json.get("por_porte")), achadasDe(json.get("por_tipo")), achadasDe(json.get("por_onde")), total.get("recusas"), corte,
				(System.nanoTime() - inicio) / 1e9);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/** O resumo de uma linha para o chat (o /dd aviao contar). */
	static String resumo(Map<String, Object> contagem) {
		Map<?, ?> corte = (Map<?, ?>) contagem.get("corte_aterro");
		Map<?, ?> sorteadas = (Map<?, ?>) contagem.get("sorteadas_na_caixa");
		Map<?, ?> total = (Map<?, ?>) sorteadas.get("total");
		return String.format(Locale.ROOT, "%s quedas fora dos aeroportos %s (couberam %s; o corte ou aterro nos cantos até %s, o teto de cada coluna %s (%s), a "
				+ "média %s); na caixa, %s sorteadas e %s achadas, por porte %s", contagem.get("quedas"), contagem.get("por_tipo"), contagem.get("avioes_que_couberam"),
				corte.get("maior_nos_cantos"), corte.get("teto_por_coluna"), tetosDe(corte), corte.get("media_nos_cantos"), total.get("sorteadas"),
				total.get("achadas"), achadasDe(sorteadas.get("por_porte")));
	}
}
