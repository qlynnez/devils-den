package com.devilsden.dev;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Predicate;

import com.devilsden.carros.Avioes;
import com.devilsden.carros.Carro;
import com.devilsden.carros.QuedasNaMetropole;
import com.devilsden.carros.Trens;
import com.devilsden.carros.bloco.BlocoCarro;
import com.devilsden.carros.bloco.BlocoMiudo;
import com.devilsden.carros.bloco.ParteDoCarro;
import com.devilsden.ruinas.cidade.FaixaDoAviao;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDoMetro;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.QuedaNaMetropole;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Classe;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Corte;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Jeito;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Plano;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Rotatoria;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.ObrasDaQueda;
import com.devilsden.ruinas.estrada.PostesDeLuz;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.povoado.Aeroportos;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.google.gson.GsonBuilder;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * As QUEDAS DE AVIÃO DENTRO DAS METRÓPOLES (QuedaNaMetropole, das Ruínas, e QuedasNaMetropole, do mod Carros), debaixo de
 * {@code /dd metropole} (ao lado da rotatória, IrNaRotatoria):
 * <pre>
 * /dd metropole quedas RAIO NOME [caminho]   (M4A2h-a, 10/10/2026) as metrópoles SORTEADAS a até RAIO blocos (até 64.000), só pelo dado
 *                                             (a semente da cidade com o sal da queda: milissegundos, sem gerar nada nem fazer planta); com
 *                                             "caminho", a planta de cada sorteada e o resumo do caminho da queda (a planta inteira, na thread
 *                                             do servidor), em saida/NOME/quedas_nas_metropoles.json: a caixa, as metrópoles da caixa, as
 *                                             sorteadas (o dado, o raio, o metrô, o aeroporto), as achadas, as sem lugar e os motivos das
 *                                             recusas; de cada achada o jeito, a família, o lugar de D, D, T, E, S, a tentativa, os prédios
 *                                             golpeados por classe, os estados trocados, as explosões tiradas e as medidas do chão cru; desde
 *                                             a parte e, o tempo da planta fria de cada sorteada e o da metrópole sem a queda mais perto dela, e
 *                                             as quedas A e B do roteiro m4a2h-metropole (a achada mais perto do centro da caixa e a mais perto
 *                                             de A)
 * /dd metropole queda contar RAIO NOME       (M4A2h-e, 10/10/2026) as quedas das metrópoles a até RAIO blocos (até 16.000), pela conta, em
 *                                             saida/NOME/queda_na_metropole.json (o que tem: contagem, abaixo)
 * /dd metropole queda ir CENA INDICE VISTA DIST ALT [JEITO] [FAMILIA]
 *                                             (M4A2h-e) a câmera na INDICE-ésima queda mais perto (pelo centro da cidade; a até 20.000 blocos
 *                                             e, sem achar, a até 64.000) com o JEITO (avenida, grade, mergulho ou qualquer) e a FAMILIA (o id
 *                                             do avião) pedidos: DIST blocos do lugar da CENA, ALT acima da base dele, olhando para ele
 * </pre>
 * As CENAs: principal (S, onde o nariz parou), toque (T), deslize (o meio de T a S), entrada (a borda da cidade pela linha, olhando o
 * primeiro prédio golpeado no voo: a VISTA tras recua pela linha, para fora da cidade), rodovia (o encontro da rodovia de pé mais perto
 * do rasgo, a linha do primeiro prédio golpeado a S, olhando o ponto do rasgo mais perto dele: a VISTA tras recua pela rodovia, o rumo
 * dela no encontro), torre (a torre cortada mais perto de quem chamou, na altura do corte: a ALT conta do corte),
 * rasgo (o meio do andar rasgado mais perto: a ALT conta do eixo, 0 é o olho no eixo), silhueta (a fachada da entrada do prédio da
 * silhueta, na altura do eixo), cauda (o meio das células do grupo da cauda que o mod Carros pôs), metro (o núcleo sobre o túnel do metrô
 * mais perto de S, ou
 * o ponto da linha do metrô mais perto do rasgo), rotatoria (o centro da rotatória de pé, com o rumo para o rasgo: a VISTA tras põe o
 * rasgo atrás dela) e cima (o meio do rasgo, do primeiro prédio golpeado a S). As VISTAs, pelo rumo do avião ali (o do voo antes de T, o
 * do deslize depois; na rodovia, o da rodovia no encontro, para dentro da cidade; na rotatória, o do centro para o rasgo): lado (o
 * esquerdo), outro_lado, frente, tras, diagonal (3/4 da frente, do lado esquerdo), diagonal_tras e cima (de cima, com o avião voando da
 * esquerda para a direita na foto). A câmera fica ABAIXO DAS NUVENS (o pé em y 180 no máximo: na 1.20.1 elas ficam em y 192), nunca a
 * menos de 3 do ponto que ela olha (num lugar alto, ela fica acima delas, e o chat diz), FORA DOS PRÉDIOS e COM A LINHA LIVRE até o ponto
 * que ela olha (Obstaculos, livre: a câmera que cai num bloco do desenho de um lote, numa sala dele, no chão ou no avião, ou cuja linha
 * até o ponto um bloco corta, anda pela vista até o olho ficar no ar com a linha livre, ou sobe; nas cenas rasgo e silhueta, de dentro de
 * propósito, a sala não conta; o chat diz; a linha desde 11/10/2026). O chat diz a cidade, a família, o jeito,
 * "S em (x, z)" (duas vistas com o mesmo S são a mesma queda), os prédios tocados e o lugar. A chave "todas" do mundo de teste
 * (ChaveDaQuedaNaMetropole, salva no mundo, ligada pelo passo "chave" do roteiro) põe a queda em toda metrópole: o chat das quedas diz se
 * ela está ligada.
 */
final class IrNaQuedaDaMetropole {
	/**
	 * O maior raio da caixa (128.000 × 128.000, ~16.400 km²: ~430 células de metrópole, ~210 metrópoles pela densidade dos mundos de teste,
	 * ~10 sorteadas).
	 */
	static final int RAIO_MAXIMO = 64000;
	/** O ir procura a até PERTO e, sem achar, a até RAIO_MAXIMO; o contar vai até CONTAR_ATE (cada cidade com a queda pede a planta). */
	static final int RAIO_MINIMO = 64;
	static final int PERTO = 20000;
	static final int CONTAR_ATE = 16000;
	/** Os limites dos números do ir (o comando e o teste dos roteiros leem os mesmos). */
	static final int INDICE_MAXIMO = 500;
	static final int DIST_MAXIMA = 600;
	static final int ALT_MINIMA = -20;
	static final int ALT_MAXIMA = 400;
	static final List<String> CENAS = List.of("principal", "toque", "deslize", "entrada", "rodovia", "torre", "rasgo", "silhueta", "cauda", "metro",
			"rotatoria", "cima");
	static final List<String> VISTAS = List.of("lado", "outro_lado", "frente", "tras", "diagonal", "diagonal_tras", "cima");
	static final String QUALQUER = "qualquer";
	static final List<String> JEITOS = List.of(QUALQUER, "avenida", "grade", "mergulho");
	/** As famílias pelo id (o da FaixaDoAviao, o mesmo do mod Carros) e "qualquer". */
	static final List<String> FAMILIAS = familias();
	/**
	 * O teto do pé da câmera: abaixo das nuvens (na 1.20.1, DimensionSpecialEffects.OverworldEffects.CLOUD_LEVEL = 192; o olho a 1,62 acima
	 * do pé; de cima delas a foto só mostra nuvem). Nunca a menos de ACIMA_DO_OLHAR do ponto que a câmera olha (o lugar alto: fica acima).
	 */
	static final double ABAIXO_DAS_NUVENS = 180;
	static final double ACIMA_DO_OLHAR = 3;
	static final double OLHO = 1.62;
	/** A torre: o alto cortado de 10 andares ou mais (ou do tipo TORRE); sem ela, qualquer alto cortado. */
	static final int ANDARES_DA_TORRE = 10;
	/** A altura em que a câmera olha o centro da rotatória (o monumento vai até 17: doc 08). */
	static final int MEIO_DO_MONUMENTO = 6;
	/** O passo ao longo da linha nas buscas (blocos). */
	static final double PASSO = 2;
	/** O teto das medidas do chão cru de uma cidade (o do QuedaNaMetropoleTest: a primeira medida, 300 na mediana e 795 no pior). */
	static final int TETO_DAS_MEDIDAS = 1000;
	/** O tempo da planta FRIA (o primeiro pedido dela feito pelo dev, quando ninguém a tinha feito), pela semente da metrópole. */
	static final Map<Long, Double> PLANTA_FRIA = new ConcurrentHashMap<>();
	/** Abaixo disto o pedido da planta foi ao guardado (o jogo ou outro comando já a tinha feito). */
	static final double FRIA_A_PARTIR_DE_MS = 5;

	/** Uma queda achada: a planta, o plano e a distância do centro da cidade a quem chamou. */
	record Achada(PlantaDaMetropole planta, Plano queda, double distancia) {
	}

	/**
	 * O lugar de uma CENA: o alvo (x, z) em volta do qual a VISTA põe a câmera, a base da ALT (y), o ponto que a câmera olha {x, y, z}, o
	 * rumo das VISTAs {fx, fz} (unitário), o que é (o chat) e o que ela olha, que não tapa a linha da câmera até o ponto (Obstaculos.linha):
	 * as células do avião olhadas ('doAlvo': a cauda; vazio nas outras cenas: nelas o avião inteiro é o assunto e não tapa nada) e o prédio
	 * olhado ('doPredio': a torre cortada, o andar rasgado, a fachada da silhueta, o primeiro prédio golpeado da entrada, o monumento da
	 * rotatória; null nas outras).
	 */
	record Lugar(double x, double z, double base, double[] olhar, double[] rumo, String descricao, Set<Long> doAlvo, Predio doPredio) {
		Lugar(double x, double z, double base, double[] olhar, double[] rumo, String descricao) {
			this(x, z, base, olhar, rumo, descricao, Set.of(), null);
		}

		Lugar(double x, double z, double base, double[] olhar, double[] rumo, String descricao, Predio doPredio) {
			this(x, z, base, olhar, rumo, descricao, Set.of(), doPredio);
		}
	}

	/** A câmera: o pé (x, y, z), o yaw e o pitch, e a altura pedida (o pé antes do teto das nuvens). */
	record Camera(double x, double y, double z, float yaw, float pitch, double pedida) {
	}

	/** A CENA não existe nesta queda (a torre, o rasgo, a silhueta, a cauda, o metrô): o motivo vai para o chat. */
	static final class SemACena extends RuntimeException {
		private static final long serialVersionUID = 1L;

		SemACena(String motivo) {
			super(motivo);
		}
	}

	private IrNaQuedaDaMetropole() {
	}

	private static List<String> familias() {
		List<String> l = new ArrayList<>();
		l.add(QUALQUER);
		for (FaixaDoAviao.Medidas m : FaixaDoAviao.MEDIDAS) {
			l.add(m.porte());
		}
		return List.copyOf(l);
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		RequiredArgumentBuilder<CommandSourceStack, Integer> altura = Commands.argument("altura", IntegerArgumentType.integer(ALT_MINIMA, ALT_MAXIMA));
		altura.executes(c -> ir(c, QUALQUER, QUALQUER)).then(Commands.argument("jeito", StringArgumentType.word())
				.executes(c -> ir(c, StringArgumentType.getString(c, "jeito"), QUALQUER)).then(Commands.argument("familia", StringArgumentType.word())
						.executes(c -> ir(c, StringArgumentType.getString(c, "jeito"), StringArgumentType.getString(c, "familia")))));
		dispatcher.register(Commands.literal("dd").then(Commands.literal("metropole")
				.then(Commands.literal("quedas").then(Commands.argument("raio", IntegerArgumentType.integer(RAIO_MINIMO, RAIO_MAXIMO))
						.then(Commands.argument("nome", StringArgumentType.word()).executes(c -> quedas(c, false))
								.then(Commands.literal("caminho").executes(c -> quedas(c, true))))))
				.then(Commands.literal("queda")
						.then(Commands.literal("contar").then(Commands.argument("raio", IntegerArgumentType.integer(RAIO_MINIMO, CONTAR_ATE))
								.then(Commands.argument("nome", StringArgumentType.word()).executes(IrNaQuedaDaMetropole::contar))))
						.then(Commands.literal("ir").then(Commands.argument("cena", StringArgumentType.word())
								.then(Commands.argument("indice", IntegerArgumentType.integer(0, INDICE_MAXIMO)).then(Commands.argument("vista",
										StringArgumentType.word()).then(Commands.argument("distancia", IntegerArgumentType.integer(0, DIST_MAXIMA)).then(altura)))))))));
	}

	// ========================================================================================================== utilidades
	/** As metrópoles da caixa de raio 'raio' em volta de (px, pz), na ordem das células. */
	static List<Povoado> daCaixa(Povoados povoados, int px, int pz, int raio) {
		List<Povoado> l = new ArrayList<>();
		for (int cx = Math.floorDiv(px - raio, Povoados.CELULA_METROPOLE); cx <= Math.floorDiv(px + raio, Povoados.CELULA_METROPOLE); cx++) {
			for (int cz = Math.floorDiv(pz - raio, Povoados.CELULA_METROPOLE); cz <= Math.floorDiv(pz + raio, Povoados.CELULA_METROPOLE); cz++) {
				Povoado m = povoados.metropoleDaCelula(cx, cz);
				if (m != null && Math.abs(m.x() - px) <= raio && Math.abs(m.z() - pz) <= raio) {
					l.add(m);
				}
			}
		}
		return l;
	}

	/** A planta da metrópole (guardada no Rodovias); o primeiro pedido frio fica no PLANTA_FRIA (o custo da primeira visita). */
	static PlantaDaMetropole planta(Rodovias r, Povoado m) {
		long t0 = System.nanoTime();
		PlantaDaMetropole p = r.plantaDaMetropole(m);
		double ms = (System.nanoTime() - t0) / 1e6;
		if (ms >= FRIA_A_PARTIR_DE_MS) {
			PLANTA_FRIA.putIfAbsent(m.semente(), ms);
		}
		return p;
	}

	static List<Long> ponto(double x, double z) {
		return List.of(Math.round(x), Math.round(z));
	}

	static double arred(double v, double passo) {
		return Math.round(v / passo) * passo;
	}

	/** O resumo do caminho de uma queda (o JSON e o chat). */
	static Map<String, Object> caminho(Plano q) {
		Map<String, Object> c = new LinkedHashMap<>();
		c.put("achada", !q.semLugar());
		c.put("motivos_das_recusas", q.motivos());
		if (q.semLugar()) {
			return c;
		}
		c.put("jeito", q.jeito().name().toLowerCase(Locale.ROOT));
		c.put("jeito_sorteado", q.jeitoSorteado().name().toLowerCase(Locale.ROOT));
		c.put("familia", q.familia());
		c.put("toneis", q.variante().toneis());
		c.put("do_aeroporto", q.doAeroporto());
		c.put("lugar_de_D", q.lugar().name().toLowerCase(Locale.ROOT));
		c.put("tentativa", q.tentativa() + 1);
		c.put("D", ponto(q.planejado()[0], q.planejado()[1]));
		c.put("T", ponto(q.toque()[0], q.toque()[2]));
		c.put("E", ponto(q.entrada()[0], q.entrada()[2]));
		c.put("S", ponto(q.parada()[0], q.parada()[2]));
		c.put("onde_parou", q.ondeParou().name().toLowerCase(Locale.ROOT));
		c.put("descida_graus", Math.round(Math.toDegrees(q.descida()) * 10) / 10.0);
		c.put("voo", Math.round(q.voo()));
		c.put("deslize_ate_S", Math.round(q.sParada() - q.sToque()));
		c.put("primeiro_toque_acima_da_rua", Math.round(q.primeiroToque() * 10) / 10.0);
		Map<String, Integer> classes = new TreeMap<>();
		boolean silhueta = false;
		for (Corte co : q.cortes()) {
			classes.merge(co.classe().letra, 1, Integer::sum);
			silhueta |= co.silhueta();
		}
		c.put("predios_por_classe", classes);
		c.put("silhueta", silhueta);
		c.put("cauda", q.cauda().pose().name().toLowerCase(Locale.ROOT));
		c.put("fogo", q.fogo().tem());
		c.put("estados_trocados", q.estadosTrocados().size());
		c.put("explosoes_tiradas", q.explosoesTiradas().size());
		c.put("montes", q.montes().size());
		c.put("destrocos_do_ar", q.destrocos().size());
		c.put("medidas_do_chao_cru", q.medidasDoChaoCru());
		c.put("ms_do_caminho", Math.round(q.msDoCaminho() * 10) / 10.0);
		c.put("ms_do_plano", Math.round(q.msDoPlano() * 10) / 10.0);
		return c;
	}

	// ============================================================================================================ /dd metropole quedas
	/** O /dd metropole quedas RAIO NOME [caminho]: as sorteadas da caixa em saida/NOME/quedas_nas_metropoles.json e o resumo no chat. */
	private static int quedas(CommandContext<CommandSourceStack> ctx, boolean comCaminho) {
		CommandSourceStack fonte = ctx.getSource();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		String nome = StringArgumentType.getString(ctx, "nome");
		Rodovias rodovias = Rodovias.de(fonte.getLevel());
		QuedaNaMetropole.Regras regras = rodovias.regrasDaQueda();
		BlockPos centro = BlockPos.containing(fonte.getPosition());
		long inicio = System.nanoTime();
		List<Povoado> caixa = daCaixa(rodovias.povoados(), centro.getX(), centro.getZ(), raio);
		List<Povoado> semAQueda = new ArrayList<>();
		for (Povoado m : caixa) {
			if (!QuedaNaMetropole.tem(rodovias.povoados(), m, regras)) {
				semAQueda.add(m);
			}
		}
		List<Map<String, Object>> sorteadas = new ArrayList<>();
		List<Povoado> achadasNaCaixa = new ArrayList<>();
		Map<String, Integer> motivos = new TreeMap<>();
		int achadas = 0;
		int semLugar = 0;
		for (Povoado m : caixa) {
			if (!QuedaNaMetropole.tem(rodovias.povoados(), m, regras)) {
				continue;
			}
			Map<String, Object> s = new LinkedHashMap<>();
			s.put("centro", ponto(m.x(), m.z()));
			s.put("raio", m.raio());
			s.put("raio_sorteado", m.raioSorteado());
			s.put("dado", Math.round(QuedaNaMetropole.dado(rodovias.povoados(), m) * 10000) / 10000.0);
			s.put("metro", PlantaDoMetro.porteDoMetro(m));
			s.put("aeroporto", Aeroportos.tem(m));
			s.put("distancia", Math.round(Math.hypot(m.x() - centro.getX(), m.z() - centro.getZ())));
			if (comCaminho) {
				long t0 = System.nanoTime();
				PlantaDaMetropole pl = planta(rodovias, m);
				s.put("ms_da_planta", Math.round((System.nanoTime() - t0) / 1e5) / 10.0);
				// a metrópole sem a queda mais perto (fria, para comparar: o custo que a queda acrescenta à primeira visita)
				Povoado vizinha = semAQueda.stream().min(Comparator.comparingDouble(o -> Math.hypot(o.x() - m.x(), o.z() - m.z()))).orElse(null);
				if (vizinha != null) {
					long t1 = System.nanoTime();
					planta(rodovias, vizinha);
					s.put("sem_a_queda_mais_perto", Map.of("centro", ponto(vizinha.x(), vizinha.z()), "ms_da_planta", Math.round((System.nanoTime() - t1)
							/ 1e5) / 10.0));
				}
				// o plano da sorteada, com o sem lugar (o queda() da planta é null nele: o contrato das partes b, c e d)
				Plano q = pl.quedaSorteada();
				s.put("caminho", caminho(q));
				if (q.semLugar()) {
					semLugar++;
				} else {
					achadas++;
					achadasNaCaixa.add(m);
				}
				q.motivos().forEach((k, n) -> motivos.merge(k, n, Integer::sum));
			}
			sorteadas.add(s);
		}
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("caixa", Map.of("centro", ponto(centro.getX(), centro.getZ()), "raio", raio));
		json.put("chave_todas", regras.todas());
		json.put("chance", regras.chance());
		json.put("metropoles_na_caixa", caixa.size());
		json.put("sorteadas", sorteadas.size());
		String ab = "";
		if (comCaminho) {
			json.put("achadas", achadas);
			json.put("sem_lugar", semLugar);
			json.put("motivos_das_recusas", motivos);
			// as quedas do roteiro m4a2h-metropole: A, a achada mais perto do centro da caixa, e B, a mais perto de A
			Povoado a = maisPerto(achadasNaCaixa, centro.getX(), centro.getZ(), null);
			Povoado b = a == null ? null : maisPerto(achadasNaCaixa, a.x(), a.z(), a);
			Map<String, Object> roteiro = new LinkedHashMap<>();
			roteiro.put("A", a == null ? null : ponto(a.x(), a.z()));
			roteiro.put("B", b == null ? null : ponto(b.x(), b.z()));
			json.put("quedas_do_roteiro", roteiro);
			ab = String.format(Locale.ROOT, "; A em %s, B em %s", a == null ? "-" : ponto(a.x(), a.z()), b == null ? "-" : ponto(b.x(), b.z()));
		}
		json.put("tempo_ms", Math.round((System.nanoTime() - inicio) / 1e6));
		json.put("lista", sorteadas);
		if (!gravar(fonte, nome, "quedas_nas_metropoles.json", json)) {
			return 0;
		}
		String texto = String.format(Locale.ROOT, "[dd] metropole quedas '%s' (raio %d%s): %d metrópoles na caixa, %d sorteadas%s%s; %.1f s", nome, raio,
				regras.todas() ? ", a chave TODAS ligada neste mundo" : "", caixa.size(), sorteadas.size(),
				comCaminho ? String.format(Locale.ROOT, ", %d achadas, %d sem lugar (os motivos %s)", achadas, semLugar, motivos) : "", ab,
				(System.nanoTime() - inicio) / 1e9);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/** A metrópole da lista mais perto de (x, z), tirando 'fora' (no empate, a de semente menor). */
	static Povoado maisPerto(List<Povoado> l, double x, double z, Povoado fora) {
		return l.stream().filter(m -> m != fora).min(Comparator.comparingDouble((Povoado m) -> Math.hypot(m.x() - x, m.z() - z))
				.thenComparingLong(Povoado::semente)).orElse(null);
	}

	private static boolean gravar(CommandSourceStack fonte, String nome, String arquivo, Map<String, Object> json) {
		try {
			Path pasta = fonte.getServer().getServerDirectory().toPath().resolve("saida").resolve(nome);
			Files.createDirectories(pasta);
			Files.writeString(pasta.resolve(arquivo), new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().serializeNulls().create().toJson(json),
					StandardCharsets.UTF_8);
			return true;
		} catch (IOException e) {
			fonte.sendFailure(Component.literal("[dd] não deu para gravar: " + e));
			return false;
		}
	}

	// ================================================================================================================ a busca
	/** O erro dos argumentos do ir (a CENA, a VISTA, o JEITO, a FAMILIA), ou null: a mesma conta que o teste dos roteiros usa. */
	static String erroDosArgumentos(String cena, String vista, String jeito, String familia) {
		if (!CENAS.contains(cena)) {
			return "a cena vai de: " + String.join(", ", CENAS);
		}
		if (!VISTAS.contains(vista)) {
			return "a vista vai de: " + String.join(", ", VISTAS);
		}
		if (!JEITOS.contains(jeito)) {
			return "o jeito vai de: " + String.join(", ", JEITOS);
		}
		if (!FAMILIAS.contains(familia)) {
			return "a família vai de: " + String.join(", ", FAMILIAS);
		}
		return null;
	}

	/** A queda serve ao jeito e à família pedidos ("qualquer" serve a tudo)? */
	static boolean serve(Plano q, String jeito, String familia) {
		return (jeito.equals(QUALQUER) || q.jeito().name().equalsIgnoreCase(jeito)) && (familia.equals(QUALQUER) || q.familia().equals(familia));
	}

	/**
	 * As quedas (a cidade com o plano: o queda() da planta não nulo) com o jeito e a família pedidos, do centro mais perto de (px, pz) ao
	 * mais longe, a até 'raio' do centro, até 'quantas' (só as plantas que a busca precisa são feitas).
	 */
	static List<Achada> achar(Rodovias r, double px, double pz, int raio, String jeito, String familia, int quantas) {
		Povoados p = r.povoados();
		List<Povoado> perto = new ArrayList<>();
		for (Povoado m : daCaixa(p, (int) Math.floor(px), (int) Math.floor(pz), raio)) {
			if (Math.hypot(m.x() - px, m.z() - pz) <= raio && QuedaNaMetropole.tem(p, m, r.regrasDaQueda())) {
				perto.add(m);
			}
		}
		perto.sort(Comparator.comparingDouble((Povoado m) -> Math.hypot(m.x() - px, m.z() - pz)).thenComparingLong(Povoado::semente));
		List<Achada> l = new ArrayList<>();
		for (Povoado m : perto) {
			PlantaDaMetropole pl = planta(r, m);
			Plano q = pl.queda();
			if (q != null && serve(q, jeito, familia)) {
				l.add(new Achada(pl, q, Math.hypot(m.x() - px, m.z() - pz)));
				if (l.size() >= quantas) {
					break;
				}
			}
		}
		return l;
	}

	// ============================================================================================================ as cenas (a conta)
	/** O rumo do avião em s: o do voo antes de T, o do deslize depois (no mergulho, sempre o do voo). */
	static double[] rumoEm(Plano q, double s) {
		return s <= q.sToque() || q.jeito() == Jeito.MERGULHO ? q.rumoDoVoo() : q.rumoDoDeslize();
	}

	/** O chão da coluna pela conta (o y do bloco de cima): o topo do núcleo, ou o chão da planta. */
	static int chao(Plano q, PlantaDaMetropole planta, double x, double z) {
		int bx = (int) Math.floor(x);
		int bz = (int) Math.floor(z);
		return q.nucleo(bx, bz) ? q.topo(bx, bz) : planta.chaoDaPlanta(bx, bz) - 1;
	}

	/** O lugar do chão (x, z): a base é o chão, e a câmera olha 2 acima dele. */
	static Lugar noChao(Plano q, PlantaDaMetropole planta, double x, double z, double[] rumo, String descricao) {
		int c = chao(q, planta, x, z);
		return new Lugar(x, z, c + 1, new double[] {x, c + 3, z}, rumo, descricao);
	}

	/** O primeiro s de um prédio golpeado (o começo do rasgo), ou T sem nenhum. */
	static double primeiroGolpe(Plano q) {
		double s = q.sToque();
		for (Corte co : q.cortes()) {
			if (co.classe().golpe()) {
				s = Math.min(s, co.sMin());
			}
		}
		return Math.max(0, s);
	}

	/** O ponto {s, distância} da linha (de 0 a S, a cada PASSO) mais perto de (x, z). */
	static double[] naLinha(Plano q, double x, double z, double desde) {
		double melhorS = desde;
		double melhor = Double.MAX_VALUE;
		for (double s = desde; s <= q.sParada() + 1e-9; s += PASSO) {
			double[] e = q.eixo(s);
			double d = Math.hypot(e[0] - x, e[2] - z);
			if (d < melhor) {
				melhor = d;
				melhorS = s;
			}
		}
		return new double[] {melhorS, melhor};
	}

	/** A direção horizontal unitária de (ax, az) para (bx, bz); se os dois coincidem, 'senao'. */
	static double[] direcao(double ax, double az, double bx, double bz, double[] senao) {
		double dx = bx - ax;
		double dz = bz - az;
		double n = Math.hypot(dx, dz);
		return n < 1e-6 ? senao : new double[] {dx / n, dz / n};
	}

	/** O meio da caixa golpeada do corte {x, z}. */
	static double[] meio(Corte co) {
		int[] c = co.caixa();
		return new double[] {(c[0] + c[3] + 1) / 2.0, (c[2] + c[5] + 1) / 2.0};
	}

	/** O corte da classe pedida mais perto de (px, pz) (pelo meio da caixa golpeada), ou null. */
	static Corte maisPerto(List<Corte> cortes, double px, double pz) {
		Corte melhor = null;
		double d = Double.MAX_VALUE;
		for (Corte co : cortes) {
			double[] m = meio(co);
			double dd = Math.hypot(m[0] - px, m[1] - pz);
			if (dd < d) {
				d = dd;
				melhor = co;
			}
		}
		return melhor;
	}

	static String predio(Corte co) {
		Predio p = co.predio();
		return String.format(Locale.ROOT, "%s de %d andares (%s, o lote [%d..%d]×[%d..%d])", p.tipo().name().toLowerCase(Locale.ROOT), p.andares(),
				co.classe().letra, p.x0(), p.x1(), p.z0(), p.z1());
	}

	/**
	 * O LUGAR DA CENA na queda achada ('px', 'pz': quem chamou, para a torre e o rasgo mais perto). Conta pura, sem o mundo (o teste da
	 * câmera a confere num mundo de mentira); SemACena quando a queda não tem o que a cena pede.
	 */
	static Lugar lugar(String cena, Achada a, Rodovias r, double px, double pz) {
		Plano q = a.queda();
		PlantaDaMetropole planta = a.planta();
		Povoado m = planta.metropole();
		double sT = q.sToque();
		double sS = q.sParada();
		switch (cena) {
			case "principal" -> {
				double[] s = q.parada();
				return noChao(q, planta, s[0], s[2], rumoEm(q, sS), "S, onde o nariz parou (" + q.ondeParou().name().toLowerCase(Locale.ROOT) + ")");
			}
			case "toque" -> {
				double[] t = q.toque();
				return noChao(q, planta, t[0], t[2], q.rumoDoVoo(), "T, o toque no chão");
			}
			case "deslize" -> {
				double[] e = q.eixo((sT + sS) / 2);
				return noChao(q, planta, e[0], e[2], rumoEm(q, sS), "o meio do deslize, de T a S");
			}
			case "cima" -> {
				// o ponto do rasgo ABERTO PARA O CÉU mais perto do meio dele (11/10/2026: o meio pode ficar debaixo de um prédio que ficou de pé
				// sobre o rasgo, a asa ou o rasgo do andar, e de cima a foto mostrava o telhado dele)
				double s0 = primeiroGolpe(q);
				double meio = (s0 + sS) / 2;
				double melhor = meio;
				procura:
				for (double d = 0; d <= (sS - s0) / 2 + 1e-9; d += PASSO) {
					for (double sg : new double[] {meio - d, meio + d}) {
						double[] e = q.eixo(sg);
						if (sg >= s0 && sg <= sS && abertoParaOCeu(r, planta, (int) Math.floor(e[0]), (int) Math.floor(e[2]))) {
							melhor = sg;
							break procura;
						}
					}
				}
				double[] e = q.eixo(melhor);
				return noChao(q, planta, e[0], e[2], rumoEm(q, sS), String.format(Locale.ROOT, "o meio do rasgo, do primeiro prédio golpeado a S%s",
						Math.abs(melhor - meio) < 1e-9 ? "" : String.format(Locale.ROOT, " (o ponto aberto para o céu a %.0f do meio)", Math.abs(melhor - meio))));
			}
			case "entrada" -> {
				// a BORDA da cidade pela linha (o último s antes de T ainda fora do círculo; sem ele, E): a VISTA tras recua pela própria linha,
				// para fora da cidade; a câmera olha o PRIMEIRO PRÉDIO GOLPEADO no voo, na altura da linha (onde o skyline ganha o degrau dos
				// cortes; sem golpe no voo, a linha na borda)
				double borda = m.raio();
				double sBorda = 0;
				for (double s = sT; s >= 0; s -= 1) {
					double[] e = q.eixo(s);
					if (Math.hypot(e[0] - m.x(), e[2] - m.z()) >= borda) {
						sBorda = s;
						break;
					}
				}
				double s0 = primeiroGolpe(q);
				boolean noPredio = s0 < sT && s0 > sBorda;
				double sOlhar = noPredio ? s0 : sBorda;
				// a base: o chão da planta no primeiro ponto da linha, da borda para dentro, no chão aplainado (o raio − 24)
				double sDentro = sBorda;
				for (double s = sBorda; s <= sT; s += 1) {
					double[] e = q.eixo(s);
					sDentro = s;
					if (Math.hypot(e[0] - m.x(), e[2] - m.z()) <= borda - PlantaDaMetropole.BORDA_DO_CHAO) {
						break;
					}
				}
				double[] b = q.eixo(sBorda);
				double[] o = q.eixo(sOlhar);
				double[] d = q.eixo(sDentro);
				int base = planta.chaoDaPlanta((int) Math.floor(d[0]), (int) Math.floor(d[2]));
				Predio primeiro = null;
				for (Corte co : q.cortes()) {
					if (noPredio && co.classe().golpe() && co.sMin() <= s0 + 1e-9) {
						primeiro = co.predio();
					}
				}
				return new Lugar(b[0], b[2], base, new double[] {o[0], o[1], o[2]}, q.rumoDoVoo(), String.format(Locale.ROOT,
						"a borda da cidade pela linha, olhando %s (a %.0f da borda e a %.0f de T, a linha %.0f acima do chão)", noPredio
								? "o primeiro prédio golpeado no voo" : "a linha na borda", sOlhar - sBorda, sT - sOlhar, o[1] - base), primeiro);
			}
			case "rodovia" -> {
				// o RASGO é a linha do primeiro prédio golpeado a S (antes dele, o avião ainda voa alto sobre a cidade inteira: a câmera
				// olharia o céu)
				double desde = primeiroGolpe(q);
				double[] melhor = null;
				double[] noRasgo = null;
				double[] rumo = null;
				double perto = Double.MAX_VALUE;
				for (Trecho t : r.rodoviasDaCidade(m)) {
					double[] dePe = planta.rodoviaConstruida(t);
					if (dePe == null) {
						continue;
					}
					// o encontro: a ponta do pedaço de pé mais perto do centro da cidade (onde a rodovia encontra a primeira rua)
					double[] p0 = naEstacao(t, dePe[0]);
					double[] p1 = naEstacao(t, dePe[1]);
					boolean noComeco = Math.hypot(p0[0] - m.x(), p0[1] - m.z()) <= Math.hypot(p1[0] - m.x(), p1[1] - m.z());
					double[] enc = noComeco ? p0 : p1;
					double[] l = naLinha(q, enc[0], enc[1], desde);
					if (l[1] < perto) {
						perto = l[1];
						melhor = enc;
						noRasgo = l;
						rumo = rumoDaRodovia(t, noComeco ? dePe[0] : dePe[1], noComeco ? dePe[1] : dePe[0]);
					}
				}
				if (melhor == null) {
					throw new SemACena("nenhuma rodovia de pé chega a esta cidade");
				}
				double sL = noRasgo[0];
				double[] e = q.eixo(sL);
				int chaoL = chao(q, planta, e[0], e[2]);
				double olharY = sL < sT ? Math.max(e[1], chaoL + 3) : chaoL + 3;
				int base = planta.chaoDaPlanta((int) Math.floor(melhor[0]), (int) Math.floor(melhor[1]));
				// o rumo das VISTAs é o da rodovia no encontro, para dentro da cidade (a VISTA tras recua por ela, para fora); o pedaço de pé
				// curto demais para dar o rumo (nunca medido): o do encontro para o rasgo
				return new Lugar(melhor[0], melhor[1], base, new double[] {e[0], olharY, e[2]}, rumo != null ? rumo
						: direcao(melhor[0], melhor[1], e[0], e[2], q.rumoDoVoo()), String.format(Locale.ROOT,
								"o encontro da rodovia em (%.0f, %.0f), a %.0f do rasgo (%s)", melhor[0], melhor[1], noRasgo[1], sL < sT ? "no voo" : "no deslize"));
			}
			case "torre" -> {
				List<Corte> altas = new ArrayList<>();
				List<Corte> altos = new ArrayList<>();
				for (Corte co : q.cortes()) {
					if (co.classe() == Classe.ALTO_CORTADO) {
						altos.add(co);
						if (co.predio().andares() >= ANDARES_DA_TORRE || co.predio().tipo() == Predio.Tipo.TORRE) {
							altas.add(co);
						}
					}
				}
				Corte co = maisPerto(altas.isEmpty() ? altos : altas, px, pz);
				if (co == null) {
					throw new SemACena("a queda não tem alto cortado (B)");
				}
				double[] c = meio(co);
				return new Lugar(c[0], c[1], co.fundo(), new double[] {c[0], co.fundo(), c[1]}, q.rumoDoVoo(), "a torre cortada: " + predio(co), co.predio());
			}
			case "rasgo", "silhueta" -> {
				List<Corte> l = new ArrayList<>();
				for (Corte co : q.cortes()) {
					if (cena.equals("silhueta") ? co.silhueta() : co.classe() == Classe.RASGO) {
						l.add(co);
					}
				}
				if (l.isEmpty() && cena.equals("rasgo")) {
					for (Corte co : q.cortes()) {
						if (co.classe() == Classe.PARADA) {
							l.add(co);
						}
					}
				}
				Corte co = maisPerto(l, px, pz);
				if (co == null) {
					throw new SemACena(cena.equals("silhueta") ? "a queda não tem a silhueta na fachada (~20% das quedas)"
							: "a queda não tem rasgo (C) nem parada no prédio (P)");
				}
				double s = cena.equals("silhueta") ? co.sMin() : (co.sMin() + co.sMax()) / 2;
				double[] e = q.eixo(s);
				return new Lugar(e[0], e[2], e[1] - OLHO, new double[] {e[0], e[1], e[2]}, rumoEm(q, s), (cena.equals("silhueta")
						? "a fachada da silhueta: " : "o andar rasgado: ") + predio(co), co.predio());
			}
			case "cauda" -> {
				// O MEIO DA CAUDA (11/10/2026, a primeira rodada no jogo: a câmera olhava 2 acima do chão debaixo do meio da seção, e a foto saía
				// com o chão queimado e a cauda fora dela): o meio da caixa das células do GRUPO da seção da cauda (a cauda, a deriva e os
				// profundores juntos), na altura do meio dela; a linha da câmera até lá passa pelas células dela
				QuedasNaMetropole.Plano pl = QuedasNaMetropole.daQueda(planta, r);
				for (QuedasNaMetropole.Posta p : pl.medidas().onde()) {
					if (!p.naCena().equals("cauda")) {
						continue;
					}
					Avioes.Secao da = null;
					for (Avioes.Secao se : pl.avioes().secoes()) {
						if (se.carro().x() == p.x() && se.carro().z() == p.z()) {
							da = se;
						}
					}
					if (da == null) {
						continue;
					}
					Set<Long> celulas = new HashSet<>();
					for (Avioes.Secao se : pl.avioes().secoes()) {
						if (se == da || da.centro() != null && Arrays.equals(se.centro(), da.centro())) {
							celulas.addAll(se.celulas());
						}
					}
					double[] c = meioDasCelulas(celulas);
					double base = da.carro().chao();
					return new Lugar(c[0], c[2], base, c, rumoEm(q, sS), String.format(Locale.ROOT, "a cauda (%s, pedida %s), o meio das %d células dela",
							p.jeito(), q.cauda().pose().name().toLowerCase(Locale.ROOT), celulas.size()), Set.copyOf(celulas), null);
				}
				throw new SemACena("a cauda não ficou (o plano pediu " + q.cauda().pose().name().toLowerCase(Locale.ROOT) + "; a cena pôs "
						+ pl.medidas().cauda() + ")");
			}
			case "metro" -> {
				PlantaDoMetro metro = planta.metro();
				if (metro == null) {
					throw new SemACena("a cidade não tem metrô (raio " + m.raio() + ", o sorteado " + m.raioSorteado() + "; o metrô a partir do sorteado "
							+ PlantaDoMetro.RAIO_MINIMO + ")");
				}
				double[] s = q.parada();
				double[] melhor = null;
				double perto = Double.MAX_VALUE;
				boolean noNucleo = false;
				// o núcleo sobre o túnel vence (o mais perto de S); sem ele, o ponto da linha do metrô mais perto do rasgo (a cada 4 blocos)
				for (PlantaDoMetro.Linha l : metro.linhas()) {
					for (int k = l.de(); k <= l.ate(); k++) {
						int x = l.x(k, 0);
						int z = l.z(k, 0);
						if (q.nucleo(x, z)) {
							double d = Math.hypot(x + 0.5 - s[0], z + 0.5 - s[2]);
							if (!noNucleo || d < perto) {
								noNucleo = true;
								perto = d;
								melhor = new double[] {x + 0.5, z + 0.5};
							}
						}
					}
				}
				if (!noNucleo) {
					for (PlantaDoMetro.Linha l : metro.linhas()) {
						for (int k = l.de(); k <= l.ate(); k += 4) {
							int x = l.x(k, 0);
							int z = l.z(k, 0);
							double d = naLinha(q, x + 0.5, z + 0.5, 0)[1];
							if (d < perto) {
								perto = d;
								melhor = new double[] {x + 0.5, z + 0.5};
							}
						}
					}
				}
				if (melhor == null) {
					throw new SemACena("o metrô da cidade não tem linha");
				}
				return noChao(q, planta, melhor[0], melhor[1], rumoEm(q, sS), noNucleo ? String.format(Locale.ROOT,
						"o núcleo sobre o túnel do metrô, a %.0f de S", perto) : String.format(Locale.ROOT, "a linha do metrô mais perto do rasgo, a %.0f da linha",
								perto));
			}
			case "rotatoria" -> {
				Rotatoria ro = planta.rotatoria();
				if (ro == null) {
					throw new SemACena("a cidade não tem rotatória");
				}
				double cx = ro.cx() + 0.5;
				double cz = ro.cz() + 0.5;
				double[] l = naLinha(q, cx, cz, primeiroGolpe(q));
				double[] e = q.eixo(l[0]);
				int piso = ro.centro().piso();
				return new Lugar(cx, cz, piso + 1, new double[] {cx, piso + MEIO_DO_MONUMENTO, cz}, direcao(cx, cz, e[0], e[2], q.rumoDoVoo()),
						String.format(Locale.ROOT, "o centro da rotatória (%s), a %.0f do rasgo", ro.tipoDoCentro().name().toLowerCase(Locale.ROOT), l[1]),
						ro.centro());
			}
			default -> throw new SemACena("a cena vai de: " + String.join(", ", CENAS));
		}
	}

	/** A coluna (x, z) fica aberta para o céu (nenhum bloco sólido do desenho de um lote da planta nela, do piso para cima)? */
	static boolean abertoParaOCeu(Rodovias r, PlantaDaMetropole planta, int x, int z) {
		for (Predio p : planta.predios()) {
			if (!p.contem(x, z)) {
				continue;
			}
			Volume v = r.volume(p, planta.explosoes());
			for (int ly = 1; ly < v.altura; ly++) {
				if (v.em(x - p.x0(), ly, z - p.z0()).solida()) {
					return false;
				}
			}
		}
		return true;
	}

	/** O meio da caixa das células {x, y, z} (o meio dos blocos). */
	static double[] meioDasCelulas(Set<Long> celulas) {
		int[] a = {Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE};
		int[] b = {Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE};
		for (long k : celulas) {
			int[] v = {BlockPos.getX(k), BlockPos.getY(k), BlockPos.getZ(k)};
			for (int i = 0; i < 3; i++) {
				a[i] = Math.min(a[i], v[i]);
				b[i] = Math.max(b[i], v[i]);
			}
		}
		return new double[] {(a[0] + b[0] + 1) / 2.0, (a[1] + b[1] + 1) / 2.0, (a[2] + b[2] + 1) / 2.0};
	}

	/** O trecho de onde sai o rumo da rodovia no encontro (blocos, ao longo dela). */
	static final double TRECHO_DO_RUMO = 4;

	/**
	 * O RUMO DA RODOVIA no encontro (a estação 'sEncontro'), para dentro da cidade: do ponto a TRECHO_DO_RUMO dele, para o lado da outra ponta
	 * do pedaço de pé ('sFora'), até ele (a tangente da rodovia ali). Null se o pedaço de pé não tem comprimento.
	 */
	static double[] rumoDaRodovia(Trecho t, double sEncontro, double sFora) {
		double passo = Math.min(TRECHO_DO_RUMO, Math.abs(sFora - sEncontro));
		if (passo < 1e-6) {
			return null;
		}
		double[] enc = naEstacao(t, sEncontro);
		double[] atras = naEstacao(t, sEncontro + Math.signum(sFora - sEncontro) * passo);
		return direcao(atras[0], atras[1], enc[0], enc[1], null);
	}

	/** O ponto {x, z} do trecho na estação s (entre os pontos dele). */
	static double[] naEstacao(Trecho t, double s) {
		double[] xs = t.xs();
		double[] zs = t.zs();
		double[] ss = t.s();
		if (s <= ss[0]) {
			return new double[] {xs[0], zs[0]};
		}
		for (int i = 0; i + 1 < ss.length; i++) {
			if (s <= ss[i + 1]) {
				double f = ss[i + 1] == ss[i] ? 0 : (s - ss[i]) / (ss[i + 1] - ss[i]);
				return new double[] {xs[i] + (xs[i + 1] - xs[i]) * f, zs[i] + (zs[i + 1] - zs[i]) * f};
			}
		}
		return new double[] {xs[xs.length - 1], zs[zs.length - 1]};
	}

	/**
	 * A CÂMERA de uma VISTA em volta do lugar: a DIST blocos do alvo, ALT acima da base, olhando o ponto do lugar; o pé no máximo em 'teto'
	 * (as nuvens: o jogo passa ABAIXO_DAS_NUVENS), mas, por causa delas, nunca a menos de ACIMA_DO_OLHAR do ponto olhado. De cima, o avião
	 * voa da esquerda para a direita na foto (o yaw é o rumo menos 90: a direita da tela é a frente do avião).
	 */
	static Camera camera(Lugar l, String vista, double dist, double alt, double teto) {
		double[] f = l.rumo();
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
		double[] o = l.olhar();
		double camX = l.x() + para[0] * dist;
		double camZ = l.z() + para[1] * dist;
		double pedida = l.base() + alt;
		double camY = pedida <= teto ? pedida : Math.max(teto, Math.min(pedida, o[1] + ACIMA_DO_OLHAR));
		return apontar(l, vista, camX, camY, camZ, pedida);
	}

	/** A câmera com o pé em (x, y, z), olhando o ponto do lugar (de cima: o avião voando da esquerda para a direita na foto). */
	static Camera apontar(Lugar l, String vista, double x, double y, double z, double pedida) {
		double[] f = l.rumo();
		double[] o = l.olhar();
		if (vista.equals("cima")) {
			return new Camera(x, y, z, Trens.rumo(f[0], f[1]) - 90, 89.9F, pedida);
		}
		double horizontal = Math.hypot(o[0] - x, o[2] - z);
		float pitch = (float) Math.toDegrees(Math.atan2(y + OLHO - o[1], Math.max(0.01, horizontal)));
		float yaw = (float) Math.toDegrees(Math.atan2(-(o[0] - x), o[2] - z));
		return new Camera(x, y, z, yaw, pitch, pedida);
	}

	// ========================================================================================================= a câmera fora dos prédios
	/** A meia largura e a altura da caixa do jogador (0,6 × 1,8: a câmera é ele). */
	static final double MEIA_LARGURA = 0.3;
	static final double ALTURA_DO_JOGADOR = 1.8;
	/** A câmera que sobe por cima do que a ocupa fica com o pé tantos blocos acima do alto da coluna (o alto do desenho do prédio). */
	static final int ACIMA_DO_PREDIO = 2;
	/** As cenas de dentro do prédio de propósito (a câmera no andar rasgado, na fachada da silhueta): só o bloco conta, a sala não. */
	static final Set<String> DE_DENTRO = Set.of("rasgo", "silhueta");

	/** A câmera fora dos prédios e o que mudou (null: nada, ela já estava livre). */
	record Livre(Camera camera, String mudanca) {
	}

	/**
	 * O QUE OCUPA O ESPAÇO DA CÂMERA, pela conta (a revisão da parte e, 10/10/2026: nas 40 quedas mais perto da origem de um mundo de
	 * mentira, o olho de 15 das ~480 câmeras dos roteiros caía num bloco de prédio, e o pé de 24). Os prédios da planta (o desenho de cada
	 * lote pelo Rodovias.volume: o mesmo que o mundo põe, com o corte da queda; x a partir de x0, y a partir do piso, z a partir de z0, como o
	 * ChaoDaMetropole.alturaDoDesenho do mod Carros), o chão da conta (o topo do núcleo ou o chão da planta, dentro do chão aplainado: o raio
	 * menos PlantaDaMetropole.BORDA_DO_CHAO) e as células do avião e dos carros jogados (o QuedasNaMetropole). As árvores, os postes e a
	 * mobília da rua não contam (finos: a foto passa).
	 */
	static final class Obstaculos {
		private final Rodovias r;
		private final PlantaDaMetropole planta;
		private final Plano q;
		private final double aplainado;
		private final Map<Long, List<Predio>> lotes = new HashMap<>();
		/** As células do avião e dos jogados, e o y mais alto delas por coluna. */
		private final Set<Long> aviao = new HashSet<>();
		private final Map<Long, Integer> altoDoAviao = new HashMap<>();

		Obstaculos(Rodovias r, PlantaDaMetropole planta, Plano q, QuedasNaMetropole.Plano doAviao) {
			this.r = r;
			this.planta = planta;
			this.q = q;
			this.aplainado = planta.metropole().raio() - PlantaDaMetropole.BORDA_DO_CHAO;
			for (Predio p : planta.predios()) {
				for (int tx = p.x0() >> 4; tx <= p.x1() >> 4; tx++) {
					for (int tz = p.z0() >> 4; tz <= p.z1() >> 4; tz++) {
						this.lotes.computeIfAbsent(chave(tx, tz), k -> new ArrayList<>()).add(p);
					}
				}
			}
			List<Set<Long>> celulas = new ArrayList<>();
			doAviao.avioes().secoes().forEach(s -> celulas.add(s.celulas()));
			doAviao.avioes().pecas().forEach(s -> celulas.add(s.celulas()));
			doAviao.jogados().forEach(s -> celulas.add(s.celulas()));
			for (Set<Long> s : celulas) {
				for (long k : s) {
					this.aviao.add(k);
					this.altoDoAviao.merge(chave(BlockPos.getX(k), BlockPos.getZ(k)), BlockPos.getY(k), Math::max);
				}
			}
		}

		/** Os obstáculos da queda achada (o plano do avião do mod Carros, guardado por queda). */
		static Obstaculos de(Rodovias r, Achada a) {
			return new Obstaculos(r, a.planta(), a.queda(), QuedasNaMetropole.daQueda(a.planta(), r));
		}

		/** Os lotes da planta que têm a coluna (x, z). */
		List<Predio> lotesEm(int x, int z) {
			List<Predio> l = new ArrayList<>(1);
			for (Predio p : this.lotes.getOrDefault(chave(x >> 4, z >> 4), List.of())) {
				if (x >= p.x0() && x <= p.x1() && z >= p.z0() && z <= p.z1()) {
					l.add(p);
				}
			}
			return l;
		}

		/** O desenho do lote (guardado no Rodovias). */
		Volume volume(Predio p) {
			return this.r.volume(p, this.planta.explosoes());
		}

		/** O chão da conta vale na coluna (dentro do chão aplainado)? */
		boolean comChao(int x, int z) {
			return Math.hypot(x + 0.5 - this.planta.metropole().x(), z + 0.5 - this.planta.metropole().z()) <= this.aplainado;
		}

		/** O que ocupa o bloco (x, y, z): o avião, um bloco sólido do desenho de um prédio ou o chão da conta; null se nada. */
		String bloco(int x, int y, int z) {
			return this.aviao.contains(BlockPos.asLong(x, y, z)) ? "o avião" : this.naConta(x, y, z);
		}

		/** O mundo pela conta, sem o avião: o bloco firme é o do desenho de um prédio ou o do chão (o teste dos apoios lê por aqui). */
		Firme firmeDaConta() {
			return (x, y, z) -> this.naConta(x, y, z) != null;
		}

		/** O bloco sólido do desenho de um prédio ou do chão da conta em (x, y, z) (o que é), ou null. */
		String naConta(int x, int y, int z) {
			return this.naConta(x, y, z, null);
		}

		/** O mesmo, sem o prédio 'menos' (o olhado). */
		String naConta(int x, int y, int z, Predio menos) {
			for (Predio p : this.lotesEm(x, z)) {
				if (menos != null && p.x0() == menos.x0() && p.z0() == menos.z0() && p.x1() == menos.x1() && p.z1() == menos.z1()) {
					// o lote olhado (o mesmo retângulo: a ficha dele pode ter o estado trocado pelo degradê)
					continue;
				}
				Volume v = this.volume(p);
				int lx = x - p.x0();
				int ly = y - p.piso();
				int lz = z - p.z0();
				if (v.dentro(lx, ly, lz) && v.em(lx, ly, lz).solida()) {
					return predio(p);
				}
			}
			return this.comChao(x, z) && y <= chao(this.q, this.planta, x + 0.5, z + 0.5) ? "o chão" : null;
		}

		/** O y do bloco sólido mais alto do desenho de um prédio na coluna (como o ChaoDaMetropole.alturaDoDesenho), ou MIN_VALUE. */
		int altoDoDesenho(int x, int z) {
			int alto = Integer.MIN_VALUE;
			for (Predio p : this.lotesEm(x, z)) {
				Volume v = this.volume(p);
				for (int ly = v.altura - 1; ly >= 0; ly--) {
					if (v.dentro(x - p.x0(), ly, z - p.z0()) && v.em(x - p.x0(), ly, z - p.z0()).solida()) {
						alto = Math.max(alto, p.piso() + ly);
						break;
					}
				}
			}
			return alto;
		}

		/** O alto da coluna: o do desenho dos prédios, o chão da conta e o avião (MIN_VALUE sem nenhum). */
		int alto(int x, int z) {
			int alto = Math.max(this.altoDoDesenho(x, z), this.altoDoAviao.getOrDefault(chave(x, z), Integer.MIN_VALUE));
			return this.comChao(x, z) ? Math.max(alto, chao(this.q, this.planta, x + 0.5, z + 0.5)) : alto;
		}

		/** O prédio em cuja casca o bloco (x, y, z) fica (entre o piso e o alto do desenho dele na coluna: numa sala), ou null. */
		Predio dentroDe(int x, int y, int z) {
			for (Predio p : this.lotesEm(x, z)) {
				Volume v = this.volume(p);
				int ly = y - p.piso();
				if (ly < 0 || ly >= v.altura) {
					continue;
				}
				for (int acima = v.altura - 1; acima > ly; acima--) {
					if (v.dentro(x - p.x0(), acima, z - p.z0()) && v.em(x - p.x0(), acima, z - p.z0()).solida()) {
						return p;
					}
				}
			}
			return null;
		}

		/**
		 * A LINHA do olho (ox, oy, oz) até o ponto do lugar (11/10/2026, a primeira rodada no jogo: a câmera livre de bloco olhava a parede do
		 * prédio da frente, e a da cauda, o chão): o que a corta (um bloco do desenho de um prédio ou do chão da conta, a cada
		 * PASSO_DA_LINHA), ou null se livre. O que a câmera olha não tapa: o prédio olhado (Lugar.doPredio) e, na cena da cauda, as células
		 * dela (Lugar.doAlvo), e só ali o resto do avião tapa (nas outras, o avião é o assunto); nem os últimos PERTO_DO_ALVO blocos antes do
		 * ponto (PERTO_DAS_CELULAS na cauda: o ponto fica no chão, na fachada ou dentro do corte olhado).
		 */
		String linha(double ox, double oy, double oz, Lugar l) {
			double[] alvo = l.olhar();
			Set<Long> doAlvo = l.doAlvo();
			double dx = alvo[0] - ox;
			double dy = alvo[1] - oy;
			double dz = alvo[2] - oz;
			double n = Math.sqrt(dx * dx + dy * dy + dz * dz);
			double ate = n - (doAlvo.isEmpty() ? PERTO_DO_ALVO : PERTO_DAS_CELULAS);
			long ultimo = Long.MIN_VALUE;
			for (double t = 0; t <= ate; t += PASSO_DA_LINHA) {
				int bx = (int) Math.floor(ox + dx * t / n);
				int by = (int) Math.floor(oy + dy * t / n);
				int bz = (int) Math.floor(oz + dz * t / n);
				long k = BlockPos.asLong(bx, by, bz);
				if (k == ultimo || doAlvo.contains(k)) {
					continue;
				}
				ultimo = k;
				String b = !doAlvo.isEmpty() && this.aviao.contains(k) ? "o avião" : this.naConta(bx, by, bz, l.doPredio());
				if (b != null) {
					return String.format(Locale.ROOT, "um bloco de %s em (%d, %d, %d), a %.0f do ponto olhado", b, bx, by, bz, n - t);
				}
			}
			return null;
		}

		/**
		 * O que ocupa a caixa do jogador com o pé em (x, y, z): um bloco (do pé à cabeça, nas colunas da caixa) ou, sem 'soBloco', a casca de um
		 * prédio em volta do olho (a sala); null se livre.
		 */
		String ocupa(double x, double y, double z, boolean soBloco) {
			for (int bx = (int) Math.floor(x - MEIA_LARGURA); bx <= (int) Math.floor(x + MEIA_LARGURA); bx++) {
				for (int bz = (int) Math.floor(z - MEIA_LARGURA); bz <= (int) Math.floor(z + MEIA_LARGURA); bz++) {
					for (int by = (int) Math.floor(y); by <= (int) Math.floor(y + ALTURA_DO_JOGADOR - 1e-6); by++) {
						String b = this.bloco(bx, by, bz);
						if (b != null) {
							return String.format(Locale.ROOT, "um bloco de %s em (%d, %d, %d)", b, bx, by, bz);
						}
					}
				}
			}
			if (!soBloco) {
				Predio p = this.dentroDe((int) Math.floor(x), (int) Math.floor(y + OLHO), (int) Math.floor(z));
				if (p != null) {
					return "uma sala de " + predio(p);
				}
			}
			return null;
		}
	}

	/** Um prédio no chat: o tipo, os andares e o lote. */
	static String predio(Predio p) {
		return String.format(Locale.ROOT, "%s de %d andares (o lote [%d..%d]×[%d..%d])", p.tipo().name().toLowerCase(Locale.ROOT), p.andares(), p.x0(),
				p.x1(), p.z0(), p.z1());
	}

	/** O passo da LINHA da câmera (blocos) e os blocos antes do ponto olhado que ela não confere (as células do alvo: só estes antes dele). */
	static final double PASSO_DA_LINHA = 0.25;
	static final double PERTO_DO_ALVO = 4;
	static final double PERTO_DAS_CELULAS = 1;
	/** O passo da busca do lugar com a linha livre (blocos, na horizontal e na altura). */
	static final double PASSO_DA_BUSCA = 4;

	/**
	 * A CÂMERA FORA DOS PRÉDIOS E COM A LINHA LIVRE: a câmera 'c' da cena fica onde está se nada a ocupa (Obstaculos.ocupa: o bloco do pé à
	 * cabeça; fora das cenas DE_DENTRO, também a sala de um prédio em volta do olho) e se a LINHA do olho até o ponto que ela olha não é
	 * cortada (Obstaculos.linha; 11/10/2026, a primeira rodada no jogo: livre de bloco, a câmera olhava a parede do prédio da frente, e a da
	 * cauda, o chão queimado; com 'comLinha' falso, só na prova, a regra de antes). Senão ANDA PELA VISTA (a reta do olho até o ponto, em
	 * 3D: a foto fica com o mesmo ângulo, um pouco mais perto), um bloco de cada vez, até o olho ficar no ar com a linha livre (até
	 * ACIMA_DO_OLHAR do ponto); sem achar (ou de cima), SOBE na própria coluna, de ACIMA_DO_PREDIO acima do alto das colunas da caixa dela,
	 * um bloco de cada vez, até a linha ficar livre (até as nuvens, ou ACIMA_DO_OLHAR acima do ponto, o que for mais alto); sem achar, a
	 * BUSCA, mais perto na horizontal e mais alto (a cada PASSO_DA_BUSCA); sem achar, fica no primeiro lugar livre de bloco e o chat diz
	 * que a linha continua cortada. Ela continua olhando o lugar.
	 */
	static Livre livre(Camera c, Lugar l, String cena, String vista, Obstaculos o) {
		return livre(c, l, cena, vista, o, true);
	}

	static Livre livre(Camera c, Lugar l, String cena, String vista, Obstaculos o, boolean comLinha) {
		if (!comLinha) {
			return livreDeAntes(c, l, cena, vista, o);
		}
		boolean soBloco = DE_DENTRO.contains(cena);
		double[] alvo = l.olhar();
		String ocupada = o.ocupa(c.x(), c.y(), c.z(), soBloco);
		String cortada = ocupada == null ? o.linha(c.x(), c.y() + OLHO, c.z(), l) : null;
		if (ocupada == null && cortada == null) {
			return new Livre(c, null);
		}
		String antes = ocupada != null ? ocupada : "a linha até o ponto olhado cortada por " + cortada;
		// 1. ANDA PELA VISTA: a reta do olho até o ponto, um bloco de cada vez (o mesmo ângulo, mais perto)
		double dx = alvo[0] - c.x();
		double dy = alvo[1] - c.y() - OLHO;
		double dz = alvo[2] - c.z();
		double longe = Math.sqrt(dx * dx + dy * dy + dz * dz);
		Camera semBloco = null;
		if (!vista.equals("cima") && longe > ACIMA_DO_OLHAR) {
			for (int k = 1; k <= longe - ACIMA_DO_OLHAR; k++) {
				double x = c.x() + dx * k / longe;
				double y = c.y() + dy * k / longe;
				double z = c.z() + dz * k / longe;
				if (o.ocupa(x, y, z, soBloco) != null) {
					continue;
				}
				if (o.linha(x, y + OLHO, z, l) == null) {
					return new Livre(apontar(l, vista, x, y, z, c.pedida()), String.format(Locale.ROOT,
							"a câmera estava em %s e andou %d blocos pela vista, para (%.0f, %.0f, %.0f)", antes, k, x, y, z));
				}
				if (semBloco == null) {
					semBloco = apontar(l, vista, x, y, z, c.pedida());
				}
			}
		}
		// 2. SOBE na própria coluna, de ACIMA_DO_PREDIO acima do alto dela até o teto (as nuvens, ou acima do ponto)
		int alto = Integer.MIN_VALUE;
		for (int bx = (int) Math.floor(c.x() - MEIA_LARGURA); bx <= (int) Math.floor(c.x() + MEIA_LARGURA); bx++) {
			for (int bz = (int) Math.floor(c.z() - MEIA_LARGURA); bz <= (int) Math.floor(c.z() + MEIA_LARGURA); bz++) {
				alto = Math.max(alto, o.alto(bx, bz));
			}
		}
		double y0 = Math.max(c.y(), alto + ACIMA_DO_PREDIO);
		double teto = Math.max(Math.max(ABAIXO_DAS_NUVENS, alvo[1] + ACIMA_DO_OLHAR), y0);
		for (double y = y0; y <= teto; y++) {
			if (o.ocupa(c.x(), y, c.z(), soBloco) == null && o.linha(c.x(), y + OLHO, c.z(), l) == null) {
				return new Livre(apontar(l, vista, c.x(), y, c.z(), c.pedida()), String.format(Locale.ROOT,
						"a câmera estava em %s e subiu de %.0f para %.0f (a linha livre)", antes, c.y(), y));
			}
		}
		// 3. A BUSCA: mais perto na horizontal (a cada PASSO_DA_BUSCA, para o ponto) e mais alto (a cada PASSO_DA_BUSCA, até o teto), o
		// primeiro lugar livre com a linha livre (o ponto entre prédios altos: de longe e baixo, nenhum lugar da vista o vê)
		double h = Math.hypot(alvo[0] - c.x(), alvo[2] - c.z());
		if (!vista.equals("cima") && h > ACIMA_DO_OLHAR) {
			for (double k = PASSO_DA_BUSCA; k <= h - ACIMA_DO_OLHAR; k += PASSO_DA_BUSCA) {
				double x = c.x() + (alvo[0] - c.x()) * k / h;
				double z = c.z() + (alvo[2] - c.z()) * k / h;
				for (double y = c.y(); y <= teto; y += PASSO_DA_BUSCA) {
					if (o.ocupa(x, y, z, soBloco) == null && o.linha(x, y + OLHO, z, l) == null) {
						return new Livre(apontar(l, vista, x, y, z, c.pedida()), String.format(Locale.ROOT,
								"a câmera estava em %s e foi para (%.0f, %.0f, %.0f), %.0f mais perto e %.0f mais alto (a linha livre)", antes, x, y, z, k,
								y - c.y()));
					}
				}
			}
		}
		if (semBloco != null) {
			return new Livre(semBloco, String.format(Locale.ROOT, "a câmera estava em %s e andou pela vista para (%.0f, %.0f, %.0f): a linha continua "
					+ "cortada", antes, semBloco.x(), semBloco.y(), semBloco.z()));
		}
		return new Livre(apontar(l, vista, c.x(), y0, c.z(), c.pedida()), String.format(Locale.ROOT,
				"a câmera estava em %s e subiu de %.0f para %.0f (%d acima do alto da coluna): a linha continua cortada", antes, c.y(), y0,
				ACIMA_DO_PREDIO));
	}

	/**
	 * A câmera fora dos prédios DE ANTES da linha (a revisão da parte e, 10/10/2026; só a prova do teste): a que algo ocupa anda pela vista,
	 * na mesma altura, até ficar livre de bloco, ou sobe para ACIMA_DO_PREDIO acima do alto da coluna; a linha até o ponto não conta.
	 */
	static Livre livreDeAntes(Camera c, Lugar l, String cena, String vista, Obstaculos o) {
		boolean soBloco = DE_DENTRO.contains(cena);
		String antes = o.ocupa(c.x(), c.y(), c.z(), soBloco);
		if (antes == null) {
			return new Livre(c, null);
		}
		double[] alvo = l.olhar();
		double longe = Math.hypot(alvo[0] - c.x(), alvo[2] - c.z());
		if (!vista.equals("cima") && longe > ACIMA_DO_OLHAR) {
			double ux = (alvo[0] - c.x()) / longe;
			double uz = (alvo[2] - c.z()) / longe;
			for (int k = 1; k <= longe - ACIMA_DO_OLHAR; k++) {
				double x = c.x() + ux * k;
				double z = c.z() + uz * k;
				if (o.ocupa(x, c.y(), z, soBloco) == null) {
					return new Livre(apontar(l, vista, x, c.y(), z, c.pedida()), String.format(Locale.ROOT,
							"a câmera estava em %s e andou %d blocos pela vista, para (%.0f, %.0f, %.0f)", antes, k, x, c.y(), z));
				}
			}
		}
		int alto = Integer.MIN_VALUE;
		for (int bx = (int) Math.floor(c.x() - MEIA_LARGURA); bx <= (int) Math.floor(c.x() + MEIA_LARGURA); bx++) {
			for (int bz = (int) Math.floor(c.z() - MEIA_LARGURA); bz <= (int) Math.floor(c.z() + MEIA_LARGURA); bz++) {
				alto = Math.max(alto, o.alto(bx, bz));
			}
		}
		double y = Math.max(c.y(), alto + ACIMA_DO_PREDIO);
		return new Livre(apontar(l, vista, c.x(), y, c.z(), c.pedida()), String.format(Locale.ROOT,
				"a câmera estava em %s e subiu de %.0f para %.0f (%d acima do alto da coluna)", antes, c.y(), y, ACIMA_DO_PREDIO));
	}

	// ============================================================================================================== /dd metropole queda ir
	private static int ir(CommandContext<CommandSourceStack> ctx, String jeito, String familia) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Rodovias rodovias = Rodovias.de(jogador.serverLevel());
		String cena = StringArgumentType.getString(ctx, "cena");
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		String vista = StringArgumentType.getString(ctx, "vista");
		String erro = erroDosArgumentos(cena, vista, jeito, familia);
		if (erro != null) {
			ctx.getSource().sendFailure(Component.literal("[dd] " + erro));
			return 0;
		}
		// a posição de quem chamou (a do comando: com "execute positioned X Y Z run", a ordem conta de lá, e a câmera ainda é o jogador)
		double px = ctx.getSource().getPosition().x;
		double pz = ctx.getSource().getPosition().z;
		List<Achada> achadas = achar(rodovias, px, pz, PERTO, jeito, familia, indice + 1);
		if (achadas.size() <= indice) {
			achadas = achar(rodovias, px, pz, RAIO_MAXIMO, jeito, familia, indice + 1);
		}
		String filtro = (jeito.equals(QUALQUER) ? "" : ", o jeito " + jeito) + (familia.equals(QUALQUER) ? "" : ", a família " + familia);
		if (achadas.size() <= indice) {
			String falha = String.format(Locale.ROOT, "[dd] só há %d quedas nas metrópoles%s a até %d blocos%s", achadas.size(), filtro, RAIO_MAXIMO,
					rodovias.regrasDaQueda().todas() ? "" : " (a chave \"todas\" está desligada neste mundo: 1 em 20)");
			DevilsDenDev.LOGGER.info(falha);
			ctx.getSource().sendFailure(Component.literal(falha));
			return 0;
		}
		Achada a = achadas.get(indice);
		Plano q = a.queda();
		Povoado m = a.planta().metropole();
		double[] s = q.parada();
		Map<String, Integer> classes = new TreeMap<>();
		int tocados = 0;
		for (Corte co : q.cortes()) {
			classes.merge(co.classe().letra, 1, Integer::sum);
			tocados += co.classe().golpe() ? 1 : 0;
		}
		String daQueda = String.format(Locale.ROOT, "a cidade em (%d, %d) de raio %d%s%s, a %.0f blocos daqui; %s de %d tonéis%s, o jeito %s, S em (%.0f, %.0f) (%s); "
				+ "%d prédios tocados %s", m.x(), m.z(), m.raio(), PlantaDoMetro.porteDoMetro(m) ? ", com metrô" : "", Aeroportos.tem(m)
						? ", com aeroporto" : "", a.distancia(), q.familia(), q.variante().toneis(), q.doAeroporto() ? " (do aeroporto)" : "",
				q.jeito().name().toLowerCase(Locale.ROOT), s[0], s[2], q.ondeParou().name().toLowerCase(Locale.ROOT), tocados, classes);
		Lugar l;
		try {
			l = lugar(cena, a, rodovias, px, pz);
		} catch (SemACena e) {
			String falha = String.format(Locale.ROOT, "[dd] queda na metrópole (%s) %d%s: %s; a câmera fica (%s)", cena, indice, filtro, e.getMessage(), daQueda);
			DevilsDenDev.LOGGER.info(falha);
			ctx.getSource().sendFailure(Component.literal(falha));
			return 0;
		}
		Camera pedida = camera(l, vista, IntegerArgumentType.getInteger(ctx, "distancia"), IntegerArgumentType.getInteger(ctx, "altura"),
				ABAIXO_DAS_NUVENS);
		// fora dos prédios (a revisão da parte e): a câmera que cai num bloco, numa sala, no chão ou no avião anda pela vista ou sobe
		Livre livre = livre(pedida, l, cena, vista, Obstaculos.de(rodovias, a));
		Camera c = livre.camera();
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), c.x(), c.y(), c.z(), c.yaw(), c.pitch());
		String nuvens = pedida.y() < pedida.pedida() - 1e-9 ? String.format(Locale.ROOT, "; a câmera desceu de %.0f para %.0f (as nuvens)", pedida.pedida(),
				pedida.y()) : "";
		nuvens += c.y() > ABAIXO_DAS_NUVENS ? String.format(Locale.ROOT, "; o lugar alto: a câmera em %.0f, acima das nuvens", c.y()) : "";
		nuvens += livre.mudanca() == null ? "" : "; " + livre.mudanca();
		String texto = String.format(Locale.ROOT, "[dd] queda na metrópole (%s) %d%s: %s; o lugar: %s em (%.0f, %.0f, %.0f); a câmera em (%.0f, %.0f, %.0f)%s", cena,
				indice, filtro, daQueda, l.descricao(), l.olhar()[0], l.olhar()[1], l.olhar()[2], c.x(), c.y(), c.z(), nuvens);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	// ============================================================================================================ /dd metropole queda contar
	private static int contar(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		String nome = StringArgumentType.getString(ctx, "nome");
		ServerLevel level = fonte.getLevel();
		long inicio = System.nanoTime();
		Map<String, Object> json = contagem(level, Rodovias.de(level), BlockPos.containing(fonte.getPosition()), raio);
		if (!gravar(fonte, nome, "queda_na_metropole.json", json)) {
			return 0;
		}
		String texto = String.format(Locale.ROOT, "[dd] metropole queda contar '%s' (raio %d): %s; %.1f s", nome, raio, resumo(json),
				(System.nanoTime() - inicio) / 1e9);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/**
	 * A CONTAGEM das quedas das metrópoles cujo círculo chega a até 'raio' de 'centro' (o /dd metropole queda contar e a parte do /dd aviao
	 * contar): de cada cidade o centro, o raio, o metrô e o aeroporto; o caminho (a família, o jeito, o rumo, a descida, D, T, E, S); os
	 * prédios por tipo e por classe; o mobiliário forçado (os objetos da sinalização e os postes de luz); os carros tirados e jogados; a
	 * cena do avião (as seções, as peças, os miúdos, as recusas); o custo e as medidas do chão cru; e, nos chunks carregados, o "no_mundo"
	 * (noMundo). As sorteadas sem lugar entram contadas.
	 */
	static Map<String, Object> contagem(ServerLevel level, Rodovias r, BlockPos centro, int raio) {
		long t0 = System.nanoTime();
		List<Map<String, Object>> lista = new ArrayList<>();
		Map<String, Object> total = new LinkedHashMap<>();
		int semLugar = 0;
		Map<String, Long> soma = new TreeMap<>();
		for (Povoado m : daCaixa(r.povoados(), centro.getX(), centro.getZ(), raio + 600)) {
			if (m.distancia(centro.getX(), centro.getZ()) > raio + m.raio() || !QuedaNaMetropole.tem(r.povoados(), m, r.regrasDaQueda())) {
				continue;
			}
			PlantaDaMetropole planta = planta(r, m);
			Plano q = planta.queda();
			if (q == null) {
				semLugar++;
				continue;
			}
			Map<String, Object> c = cidade(r, planta, q, centro);
			Map<String, Object> mundo = level == null ? null : noMundo(level, r, planta, q, QuedasNaMetropole.daQueda(planta, r));
			if (mundo != null) {
				c.put("no_mundo", mundo);
				somar(soma, "no_mundo", mundo);
			}
			somar(soma, "carros", c.get("carros"));
			somar(soma, "aviao", c.get("aviao"));
			lista.add(c);
		}
		total.put("quedas", lista.size());
		total.put("sorteadas_sem_lugar", semLugar);
		total.putAll(soma);
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("centro", ponto(centro.getX(), centro.getZ()));
		json.put("raio", raio);
		json.put("chave_todas", r.regrasDaQueda().todas());
		json.put("total", total);
		json.put("tempo_ms", Math.round((System.nanoTime() - t0) / 1e6));
		json.put("lista", lista);
		return json;
	}

	/** Soma os números de um mapa (com os mapas de dentro achatados: "no_mundo.nucleo.diferentes") em 'soma'. */
	@SuppressWarnings("unchecked")
	static void somar(Map<String, Long> soma, String prefixo, Object o) {
		if (o instanceof Map<?, ?> mapa) {
			for (Map.Entry<String, Object> e : ((Map<String, Object>) mapa).entrySet()) {
				somar(soma, prefixo + "." + e.getKey(), e.getValue());
			}
		} else if (o instanceof Integer || o instanceof Long) {
			soma.merge(prefixo, ((Number) o).longValue(), Long::sum);
		}
	}

	/** O que a conta diz de uma cidade com a queda (sem o mundo). */
	static Map<String, Object> cidade(Rodovias r, PlantaDaMetropole planta, Plano q, BlockPos centro) {
		Povoado m = planta.metropole();
		Map<String, Object> c = new LinkedHashMap<>();
		c.put("centro", ponto(m.x(), m.z()));
		c.put("raio", m.raio());
		c.put("metro", planta.metro() != null);
		c.put("aeroporto", Aeroportos.tem(m));
		c.put("distancia", Math.round(Math.hypot(m.x() - centro.getX(), m.z() - centro.getZ())));
		Map<String, Object> caminho = caminho(q);
		caminho.put("rumo_do_voo_graus", arred(Trens.rumo(q.rumoDoVoo()[0], q.rumoDoVoo()[1]), 0.1));
		caminho.put("rumo_do_deslize_graus", arred(Trens.rumo(q.rumoDoDeslize()[0], q.rumoDoDeslize()[1]), 0.1));
		caminho.put("rolagem_graus", arred(Math.toDegrees(q.rolagem()), 0.1));
		c.put("caminho", caminho);
		// os prédios por tipo e por classe
		Map<String, Map<String, Integer>> porTipo = new TreeMap<>();
		Map<String, Integer> porClasse = new TreeMap<>();
		List<Object> silhueta = null;
		for (Corte co : q.cortes()) {
			porTipo.computeIfAbsent(co.predio().tipo().name().toLowerCase(Locale.ROOT), k -> new TreeMap<>()).merge(co.classe().letra, 1, Integer::sum);
			porClasse.merge(co.classe().letra, 1, Integer::sum);
			if (co.silhueta()) {
				silhueta = List.of(co.predio().tipo().name().toLowerCase(Locale.ROOT), ponto(meio(co)[0], meio(co)[1]));
			}
		}
		Map<String, Object> predios = new LinkedHashMap<>();
		predios.put("por_classe", porClasse);
		predios.put("por_tipo", porTipo);
		predios.put("silhueta", silhueta);
		c.put("predios", predios);
		c.put("mobiliario_forcado", mobiliario(r, planta, q));
		// o avião e os carros (o mod Carros)
		QuedasNaMetropole.Plano pl = QuedasNaMetropole.daQueda(planta, r);
		QuedasNaMetropole.Medidas md = pl.medidas();
		Map<String, Object> carros = new LinkedHashMap<>();
		carros.put("tirados", md.tirados());
		carros.put("varridos", md.varridos());
		carros.put("jogados", md.jogados());
		carros.put("queimados", md.queimados());
		c.put("carros", carros);
		Map<String, Object> aviao = new LinkedHashMap<>();
		aviao.put("jeito", md.jeito());
		aviao.put("partido", md.partido());
		aviao.put("cauda", md.cauda() == null ? null : md.cauda().name().toLowerCase(Locale.ROOT));
		aviao.put("secoes_pedidas", md.pedidas());
		aviao.put("secoes_postas", md.postas());
		aviao.put("secoes", pl.avioes().secoes().size());
		aviao.put("pecas", pl.avioes().pecas().size());
		aviao.put("miudos", pl.avioes().miudos().size());
		aviao.put("montes", pl.montes().size());
		aviao.put("rasgos", md.rasgos());
		aviao.put("rasgos_com_rastro", md.comRastro());
		aviao.put("recusas", new TreeMap<>(md.recusas()));
		Map<String, Integer> papeis = new TreeMap<>();
		for (QuedasNaMetropole.Posta p : md.onde()) {
			papeis.merge(p.naCena(), 1, Integer::sum);
		}
		aviao.put("postas_por_papel", papeis);
		c.put("aviao", aviao);
		Map<String, Object> custo = new LinkedHashMap<>();
		custo.put("ms_do_caminho", arred(q.msDoCaminho(), 0.1));
		custo.put("ms_do_plano", arred(q.msDoPlano(), 0.1));
		custo.put("ms_do_aviao", arred(md.ms(), 0.1));
		custo.put("medidas_do_chao_cru", q.medidasDoChaoCru());
		custo.put("teto_das_medidas", TETO_DAS_MEDIDAS);
		Double fria = PLANTA_FRIA.get(m.semente());
		custo.put("ms_da_planta_fria", fria == null ? null : arred(fria, 0.1));
		c.put("custo", custo);
		return c;
	}

	/**
	 * O MOBILIÁRIO FORÇADO: os objetos que a queda mudou na sinalização (Sinalizacao.naQueda: por tipo, o que ficou) e os postes de luz das
	 * ruas da extensão da queda pelo estadoDoPoste do plano (os que não nascem e os mudados, pelo estado).
	 */
	static Map<String, Object> mobiliario(Rodovias r, PlantaDaMetropole planta, Plano q) {
		Map<String, Map<String, Integer>> objetos = new TreeMap<>();
		for (Sinalizacao.NaQueda n : r.sinalizacao(planta.metropole()).naQueda()) {
			objetos.computeIfAbsent(n.tipo().name().toLowerCase(Locale.ROOT), k -> new TreeMap<>()).merge(n.depois(), 1, Integer::sum);
		}
		int[] e = q.extensao();
		int perto = 0;
		int naoNascem = 0;
		Map<String, Integer> mudados = new TreeMap<>();
		for (Trecho t : planta.ruas()) {
			for (PostesDeLuz.Poste p : PostesDeLuz.doTrecho(t, r.desgaste())) {
				if (p.x() < e[0] || p.x() > e[2] || p.z() < e[1] || p.z() > e[3]) {
					continue;
				}
				perto++;
				PostesDeLuz.Poste depois = q.estadoDoPoste(p);
				if (depois == null) {
					naoNascem++;
				} else if (!depois.equals(p)) {
					mudados.merge(depois.estado().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
				}
			}
		}
		Map<String, Object> f = new LinkedHashMap<>();
		f.put("objetos", objetos);
		f.put("postes", Map.of("na_extensao", perto, "nao_nascem", naoNascem, "mudados", mudados));
		return f;
	}

	// =================================================================================================================== o mundo
	/** O bloco proibido na caixa da queda (o plano, 3.10): o fluido (a água, a lava, os líquidos do ermo), o fogo, a fogueira, o magma. */
	static final Predicate<BlockState> PROIBIDO = s -> !s.getFluidState().isEmpty() || s.is(BlockTags.FIRE) || s.is(BlockTags.CAMPFIRES)
			|| s.is(Blocks.MAGMA_BLOCK);

	/** A coluna como chave. */
	static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	/** O pedaço de veículo (o avião, os carros, os miúdos) não conta como o chão nem como o prédio. */
	static boolean veiculo(BlockState s) {
		return s.getBlock() instanceof ParteDoCarro || s.getBlock() instanceof BlocoCarro || s.getBlock() instanceof BlocoMiudo;
	}

	/**
	 * O NO_MUNDO (só nos chunks carregados; a crítica do plano, 15): o mundo contra a conta. O esperado em cada número "diferentes",
	 * "blocos" e "entidades": 0.
	 * <ul>
	 * <li>o núcleo e os montes fora dos lotes: as colunas do ObrasDaQueda.doChunk (a conta do chunk) cujo topo no mundo (o bloco firme mais
	 * alto, sem o avião, os carros e os miúdos) difere do ALTO da obra (o bloco de cima que ela deixa: o topo do plano e, no núcleo com a
	 * laje solta da beira, a laje; topos), fora das colunas dos montes de meio cobrir do mod Carros (que ficam em cima dele);</li>
	 * <li>os FLUIDOS E O FOGO na PEGADA da queda (pegada, fluidos: na coluna que a queda escreve, do piso dela para cima, ou encostados de
	 * lado nela, acima do piso; 11/10/2026: era a caixa inteira dos chunks da queda, do chão da cidade − 24 para cima, e a lava contada nas
	 * rodadas era toda das cavernas e dos lagos de lava debaixo da cidade); os NATURAIS da caixa (o resto: o terreno debaixo da cidade)
	 * contados à parte, com o mais raso deles debaixo da pegada;</li>
	 * <li>as entidades na caixa da queda, sem os jogadores (nenhuma: o avião e os carros são blocos);</li>
	 * <li>os pedaços soltos nos prédios golpeados com o lote inteiro carregado: os blocos firmes (sem os veículos) do lote que não se ligam
	 * ao chão dele (o piso e o de baixo) pelas seis faces (o desabar do Arquiteto no mundo);</li>
	 * <li>desde a revisão da parte e (10/10/2026; a crítica, 15, "as lâminas e os pedaços pendurados achados no mundo" e "os pisos onde as
	 * peças se apoiam"), nesses mesmos prédios, as LÂMINAS e os PENDURADOS que o mundo tem além da conta (lotes), e os APOIOS do avião
	 * (apoios: desde 11/10/2026, pelo DESENHO, o que o jogador vê, como as cenas o apoiam; pelas células, à parte) e os MONTES do avião (as
	 * colunas dos montes de meio cobrir do mod Carros: o topo no mundo é o monte ou o chão debaixo dele).</li>
	 * </ul>
	 */
	static Map<String, Object> noMundo(ServerLevel level, Rodovias r, PlantaDaMetropole planta, Plano q, QuedasNaMetropole.Plano aviao) {
		Set<Long> montesDoCarro = new HashSet<>();
		Set<Long> celulasDosMontes = new HashSet<>();
		for (QuedasNaMetropole.Monte k : aviao.montes()) {
			montesDoCarro.add(chave(k.x(), k.z()));
			celulasDosMontes.add(BlockPos.asLong(k.x(), k.y(), k.z()));
		}
		int carregados = 0;
		Topos topos = new Topos();
		List<int[]> fluidos = new ArrayList<>();
		List<String> ids = new ArrayList<>();
		int fundo = planta.chaoDaPlanta(planta.metropole().x(), planta.metropole().z()) - 24;
		TopoDoMundo topoNoMundo = (x, z) -> IrNaQueda.topoNoMundo(level, x, z);
		for (long k : q.chunks()) {
			int cx = (int) (k >> 32);
			int cz = (int) k;
			LevelChunk ch = level.hasChunk(cx, cz) ? level.getChunkSource().getChunkNow(cx, cz) : null;
			if (ch == null) {
				continue;
			}
			carregados++;
			ObrasDaQueda.Obras obras = ObrasDaQueda.doChunk(q, planta, r.greide(), r.desgaste(), r.povoados(), p -> r.volume(p, planta.explosoes()), cx * 16,
					cz * 16, Set.of());
			topos(obras, montesDoCarro, topoNoMundo, true, topos);
			// os fluidos e o fogo da caixa (o palette diz depressa se a seção pode ter algum): a pegada os separa depois
			LevelChunkSection[] secoes = ch.getSections();
			for (int i = 0; i < secoes.length; i++) {
				LevelChunkSection se = secoes[i];
				int y0 = ch.getSectionYFromSectionIndex(i) << 4;
				if (y0 + 15 < fundo || se.hasOnlyAir() || !se.maybeHas(PROIBIDO)) {
					continue;
				}
				for (int y = 0; y < 16; y++) {
					for (int z = 0; z < 16; z++) {
						for (int x = 0; x < 16; x++) {
							BlockState s = se.getBlockState(x, y, z);
							if (y0 + y >= fundo && PROIBIDO.test(s)) {
								fluidos.add(new int[] {cx * 16 + x, y0 + y, cz * 16 + z});
								ids.add(s.getFluidState().isEmpty() ? BuiltInRegistries.BLOCK.getKey(s.getBlock()).toString()
										: BuiltInRegistries.FLUID.getKey(s.getFluidState().getType()).toString());
							}
						}
					}
				}
			}
		}
		// as entidades na caixa da queda (sem os jogadores)
		int[] e = q.extensao();
		Map<String, Integer> entidades = new TreeMap<>();
		for (Entity en : level.getEntities((Entity) null, new AABB(e[0], fundo, e[1], e[2] + 1, level.getMaxBuildHeight(), e[3] + 1),
				en -> !(en instanceof Player))) {
			entidades.merge(BuiltInRegistries.ENTITY_TYPE.getKey(en.getType()).toString(), 1, Integer::sum);
		}
		Fluidos f = fluidos(pegada(r, planta, q, aviao), fluidos, ids, true);
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("chunks_carregados", carregados);
		m.put("chunks_da_queda", q.chunks().size());
		m.put("nucleo", Map.of("colunas", topos.nucleo()[0], "diferentes", topos.nucleo()[1]));
		m.put("montes", Map.of("colunas", topos.montes()[0], "diferentes", topos.montes()[1]));
		m.put("exemplos", topos.exemplos());
		m.put("fluidos_e_fogo", Map.of("blocos", f.naQueda().values().stream().mapToInt(Integer::intValue).sum(), "por_bloco", f.naQueda(), "exemplos",
				f.exemplos()));
		Map<String, Object> naturais = new LinkedHashMap<>();
		naturais.put("blocos", f.naturais().values().stream().mapToInt(Integer::intValue).sum());
		naturais.put("por_bloco", f.naturais());
		naturais.put("debaixo_da_pegada", f.debaixo());
		naturais.put("a_mais_rasa_debaixo_da_pegada", f.debaixo() == 0 ? null : f.maisRasa());
		m.put("fluidos_naturais", naturais);
		m.put("entidades", Map.of("entidades", entidades.values().stream().mapToInt(Integer::intValue).sum(), "por_tipo", entidades));
		// os prédios golpeados (os soltos, as lâminas e os pendurados), os apoios do avião e os montes dele (a revisão da parte e)
		m.putAll(lotes(level, r, planta, q, celulasDosMontes));
		List<Apoiada> apoiadas = apoiadas(aviao);
		Predicate<Apoiada> carregada = a -> carregados(level, a.chunks());
		Map<String, Object> apoios = new LinkedHashMap<>(apoiosPeloDesenho(superficieDoMundo(level), apoiadas, carregada));
		apoios.put("pelas_celulas", apoiosPelasCelulas(firmeDoMundo(level), apoiadas, carregada));
		m.put("apoios", apoios);
		m.put("montes_do_aviao", montesDoAviao(level, aviao));
		return m;
	}

	// ------------------------------------------------------------------------------------------- o núcleo e os montes no mundo
	/** O topo de uma coluna do mundo (o y do bloco firme mais alto, sem os veículos: o noMundo lê o ServerLevel; o teste, a conta). */
	interface TopoDoMundo {
		int em(int x, int z);
	}

	/** O núcleo e os montes contra o mundo: {colunas, diferentes} de cada um, e até 8 exemplos. */
	record Topos(int[] nucleo, int[] montes, List<Object> exemplos) {
		Topos() {
			this(new int[2], new int[2], new ArrayList<>());
		}
	}

	/**
	 * O NÚCLEO E OS MONTES DE UM CHUNK contra o mundo, somados em 't': as colunas das obras (sem a queimada e sem as dos montes de meio
	 * cobrir do mod Carros) com o topo do mundo diferente do ALTO da obra (ObrasDaQueda.Coluna.alto: o topo e, no núcleo com a laje solta
	 * da beira, a laje). ⛑ 11/10/2026, a primeira rodada no jogo: o núcleo era conferido pelo topo do plano, e a laje solta, que a própria
	 * obra põe em cima dele, contava como o núcleo 1 acima da conta (as 7 colunas diferentes da queda pela avenida, todas); 'comALaje' falso
	 * só na prova (a conta de antes).
	 */
	static void topos(ObrasDaQueda.Obras obras, Set<Long> montesDoCarro, TopoDoMundo mundo, boolean comALaje, Topos t) {
		for (ObrasDaQueda.Coluna c : obras.colunas()) {
			if (c.tipo() == ObrasDaQueda.Tipo.QUEIMADA || montesDoCarro.contains(chave(c.x(), c.z()))) {
				continue;
			}
			boolean doNucleo = c.tipo() == ObrasDaQueda.Tipo.NUCLEO;
			int conta = comALaje ? c.alto() : c.topo();
			int noMundo = mundo.em(c.x(), c.z());
			int[] n = doNucleo ? t.nucleo() : t.montes();
			n[0]++;
			if (noMundo != conta) {
				n[1]++;
				if (t.exemplos().size() < 8) {
					t.exemplos().add(Map.of("tipo", doNucleo ? "nucleo" : "monte", "x", c.x(), "z", c.z(), "conta", conta, "mundo", noMundo));
				}
			}
		}
	}

	// ------------------------------------------------------------------------------------------- os fluidos e a pegada da queda
	/**
	 * A PEGADA DA QUEDA (11/10/2026, a primeira rodada no jogo: a lava que o no_mundo contava na caixa da queda era a das cavernas, dos lagos
	 * de lava e das fontes do terreno, de 6 a 30 blocos abaixo da rua, nenhuma aberta para o céu nem na queda, lida no mundo salvo): de
	 * cada coluna que a queda escreve, o y do bloco mais baixo que ela escreve (o PISO dela): as colunas do ObrasDaQueda (o núcleo, do vão
	 * enchido debaixo do topo; o monte, do vão debaixo da base; o chão queimado, o bloco que queima), os lotes dos prédios golpeados (o piso
	 * − 1: o corte, o núcleo vazio, o monte e o entulho ficam do piso para cima) e as células do avião, dos carros jogados, dos miúdos e dos
	 * montes de meio cobrir do mod Carros (a mais baixa − 1: o chão debaixo delas).
	 */
	static Map<Long, Integer> pegada(Rodovias r, PlantaDaMetropole planta, Plano q, QuedasNaMetropole.Plano aviao) {
		Map<Long, Integer> p = new HashMap<>();
		for (long k : q.chunks()) {
			ObrasDaQueda.Obras obras = ObrasDaQueda.doChunk(q, planta, r.greide(), r.desgaste(), r.povoados(), pr -> r.volume(pr, planta.explosoes()),
					(int) (k >> 32) * 16, (int) k * 16, Set.of());
			for (ObrasDaQueda.Coluna c : obras.colunas()) {
				int piso = Integer.MAX_VALUE;
				for (ObrasDaQueda.Faixa f : c.faixas()) {
					piso = Math.min(piso, Math.min(f.y0(), f.y1()));
				}
				p.merge(chave(c.x(), c.z()), piso, Math::min);
			}
		}
		for (Corte co : q.cortes()) {
			if (!co.classe().golpe()) {
				continue;
			}
			Predio pr = co.predio();
			for (int x = pr.x0(); x <= pr.x1(); x++) {
				for (int z = pr.z0(); z <= pr.z1(); z++) {
					p.merge(chave(x, z), pr.piso() - 1, Math::min);
				}
			}
		}
		Consumer<Long> celula = k -> p.merge(chave(BlockPos.getX(k), BlockPos.getZ(k)), BlockPos.getY(k) - 1, Math::min);
		aviao.avioes().secoes().forEach(x -> x.celulas().forEach(celula));
		aviao.avioes().pecas().forEach(x -> x.celulas().forEach(celula));
		aviao.jogados().forEach(x -> x.celulas().forEach(celula));
		aviao.avioes().miudos().forEach(x -> p.merge(chave(x.x(), x.z()), x.y() - 1, Math::min));
		aviao.montes().forEach(x -> p.merge(chave(x.x(), x.z()), x.y() - 1, Math::min));
		return p;
	}

	/**
	 * Os fluidos e o fogo da caixa pela pegada: NA QUEDA (naQueda, por bloco, e até 8 exemplos {x, y, z}: o esperado, nenhum) o que fica na
	 * coluna da pegada do piso dela para cima, ou encostado de lado numa coluna dela acima do piso dela (escorreria para dentro); NATURAIS o
	 * resto (o terreno debaixo da cidade), com quantos ficam debaixo da pegada e o mais raso deles (o piso da coluna menos o y).
	 * 'pelaPegada' falso só na prova (a regra de antes: toda a caixa conta como da queda).
	 */
	record Fluidos(Map<String, Integer> naQueda, List<Object> exemplos, Map<String, Integer> naturais, int debaixo, int maisRasa) {
	}

	static Fluidos fluidos(Map<Long, Integer> pegada, List<int[]> blocos, List<String> ids, boolean pelaPegada) {
		Map<String, Integer> naQueda = new TreeMap<>();
		Map<String, Integer> naturais = new TreeMap<>();
		List<Object> exemplos = new ArrayList<>();
		int debaixo = 0;
		int maisRasa = Integer.MAX_VALUE;
		for (int i = 0; i < blocos.size(); i++) {
			int[] b = blocos.get(i);
			Integer piso = pegada.get(chave(b[0], b[2]));
			boolean naPegada = !pelaPegada || piso != null && b[1] >= piso;
			for (int[] v : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
				Integer lado = pegada.get(chave(b[0] + v[0], b[2] + v[1]));
				naPegada |= lado != null && b[1] > lado;
			}
			if (naPegada) {
				naQueda.merge(ids.get(i), 1, Integer::sum);
				if (exemplos.size() < 8) {
					exemplos.add(List.of(b[0], b[1], b[2]));
				}
			} else {
				naturais.merge(ids.get(i), 1, Integer::sum);
				if (piso != null) {
					debaixo++;
					maisRasa = Math.min(maisRasa, piso - b[1]);
				}
			}
		}
		return new Fluidos(naQueda, exemplos, naturais, debaixo, maisRasa);
	}

	/** O mundo lido bloco a bloco: o bloco firme (o noMundo lê o ServerLevel, sem os veículos; o teste lê a conta). */
	interface Firme {
		boolean em(int x, int y, int z);
	}

	/** O bloco firme do mundo: nem ar, nem planta (o que se troca), nem pedaço de veículo (o avião, os carros, os miúdos). */
	static Firme firmeDoMundo(ServerLevel level) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		return (x, y, z) -> {
			BlockState s = level.getBlockState(pos.set(x, y, z));
			return !s.isAir() && !s.canBeReplaced() && !veiculo(s);
		};
	}

	/** Os chunks (as chaves do mod Carros: Avioes.chunk) estão todos carregados? */
	static boolean carregados(ServerLevel level, Set<Long> chunks) {
		for (long k : chunks) {
			if (!level.hasChunk((int) (k >> 32), (int) k)) {
				return false;
			}
		}
		return true;
	}

	// ------------------------------------------------------------------------------------- os prédios golpeados no mundo (lotes)
	/** Quantos blocos acima do alto do prédio o lote é lido (o que ficou voando acima dele). */
	static final int ACIMA_DO_LOTE = 16;
	/**
	 * A regra do pedaço fino e do balanço das Ruínas (o Balanco: a crítica, 5c; D 4.2), lida no mundo: a coluna fina sobe mais de
	 * ALTURA_DO_PEDACO acima da base larga dela (a altura até onde ela faz parte de um quadrado de LARGURA × LARGURA colunas); o concreto a mais
	 * de CONCRETO de um apoio na camada, o aço a mais de ACO.
	 */
	static final int LARGURA = 6;
	static final int ALTURA_DO_PEDACO = 16;
	static final int CONCRETO = 4;
	static final int ACO = 6;
	static final int LONGE = Integer.MAX_VALUE / 4;

	/**
	 * A CONFERÊNCIA DE UM PRÉDIO GOLPEADO no mundo ('mundo', lido no lote do piso − 1 até o alto do prédio + ACIMA_DO_LOTE), contra o desenho
	 * dele ('conta': o Rodovias.volume, com o corte da queda; x a partir de x0, y a partir do piso, z a partir de z0):
	 * <ul>
	 * <li>os SOLTOS: os blocos firmes que não se ligam pelas seis faces aos de baixo (o piso e o de baixo dele): o desabar do Arquiteto;</li>
	 * <li>as LÂMINAS: as colunas finas no mundo (a regra do pedaço fino, sem o vidro e sem o entulho solto em cima, pelo tipo da conta) que
	 * não são finas no desenho; e as finas do mundo, todas (a medida: o mastro e a torre da igreja, finos de propósito, entram);</li>
	 * <li>os PENDURADOS: os blocos da estrutura do mundo (firmes, sem o vidro da conta) mais longe de um apoio na camada (o bloco com o de
	 * baixo da estrutura; o caminho pelos quatro vizinhos) que o limite (o concreto 4, o aço 6) e que o mesmo bloco no desenho (a laje
	 * que o desenho aprovado já tem a 5 da parede, numa sala de 12, fica): a laje em balanço que ainda encosta por uma face.</li>
	 * </ul>
	 * Os pendurados e as lâminas DO DESENHO são dos testes das Ruínas (o Balanco: nada pendurado contra o desenho de antes do corte); aqui só
	 * o que o mundo tem além dele (o esperado, 0 nos três). Conta pura, sobre o mundo lido.
	 */
	static Lote conferirLote(Predio p, Volume conta, Firme mundo, int alturaMaxima) {
		int w = p.x1() - p.x0() + 1;
		int d = p.z1() - p.z0() + 1;
		int h = Math.min(alturaMaxima - p.piso(), Math.max(conta.altura, p.altura()) + ACIMA_DO_LOTE);
		// o mundo do piso − 1 (yy 0) para cima
		int hh = h + 1;
		boolean[] firme = new boolean[w * d * hh];
		for (int yy = 0; yy < hh; yy++) {
			for (int z = 0; z < d; z++) {
				for (int x = 0; x < w; x++) {
					firme[(yy * d + z) * w + x] = mundo.em(p.x0() + x, p.piso() - 1 + yy, p.z0() + z);
				}
			}
		}
		// os soltos (seis faces, a partir do piso − 1 e do piso)
		boolean[] visto = new boolean[firme.length];
		ArrayDeque<Integer> fila = new ArrayDeque<>();
		for (int i = 0; i < 2 * w * d && i < firme.length; i++) {
			if (firme[i]) {
				visto[i] = true;
				fila.add(i);
			}
		}
		while (!fila.isEmpty()) {
			int i = fila.poll();
			int x = i % w;
			int z = (i / w) % d;
			int y = i / (w * d);
			int[][] viz = {{x - 1, z, y}, {x + 1, z, y}, {x, z - 1, y}, {x, z + 1, y}, {x, z, y - 1}, {x, z, y + 1}};
			for (int[] v : viz) {
				if (v[0] < 0 || v[0] >= w || v[1] < 0 || v[1] >= d || v[2] < 0 || v[2] >= hh) {
					continue;
				}
				int j = (v[2] * d + v[1]) * w + v[0];
				if (firme[j] && !visto[j]) {
					visto[j] = true;
					fila.add(j);
				}
			}
		}
		List<int[]> soltos = new ArrayList<>();
		for (int i = 0; i < firme.length; i++) {
			if (firme[i] && !visto[i]) {
				soltos.add(new int[] {p.x0() + i % w, p.piso() - 1 + i / (w * d), p.z0() + (i / w) % d});
			}
		}
		// a estrutura (do piso para cima): a do mundo pelo tipo da conta (o vidro não segura nada); a da conta
		boolean[] doMundo = new boolean[w * d * h];
		boolean[] daConta = new boolean[w * d * h];
		Peca[] pecas = new Peca[w * d * h];
		for (int y = 0; y < h; y++) {
			for (int z = 0; z < d; z++) {
				for (int x = 0; x < w; x++) {
					int i = (y * d + z) * w + x;
					Peca pc = conta.dentro(x, y, z) ? conta.em(x, y, z) : Peca.NADA;
					pecas[i] = pc;
					doMundo[i] = firme[((y + 1) * d + z) * w + x] && !vidro(pc);
					daConta[i] = pc.solida() && !vidro(pc);
				}
			}
		}
		// os pendurados: mais longe do apoio que o limite e que o desenho
		int[] dMundo = distancias(doMundo, w, h, d);
		int[] dConta = distancias(daConta, w, h, d);
		List<int[]> pendurados = new ArrayList<>();
		for (int y = 1; y < h; y++) {
			for (int z = 0; z < d; z++) {
				for (int x = 0; x < w; x++) {
					int i = (y * d + z) * w + x;
					if (doMundo[i] && dMundo[i] > Math.max(aco(pecas[i]) ? ACO : CONCRETO, daConta[i] ? dConta[i] : 0)) {
						pendurados.add(new int[] {p.x0() + x, p.piso() + y, p.z0() + z, Math.min(dMundo[i], 999)});
					}
				}
			}
		}
		// as lâminas: finas no mundo, não no desenho
		boolean[] finaNoMundo = finas(doMundo, pecas, w, h, d);
		boolean[] finaNaConta = finas(daConta, pecas, w, h, d);
		int[] altoNoMundo = altos(doMundo, pecas, w, h, d);
		int[] base = baseLarga(altoNoMundo, w, d);
		int finas = 0;
		List<int[]> laminas = new ArrayList<>();
		for (int i = 0; i < w * d; i++) {
			finas += finaNoMundo[i] ? 1 : 0;
			if (finaNoMundo[i] && !finaNaConta[i]) {
				laminas.add(new int[] {p.x0() + i % w, p.z0() + i / w, p.piso() + altoNoMundo[i], p.piso() + base[i]});
			}
		}
		return new Lote(soltos, finas, laminas, pendurados);
	}

	/** O que a conferência de um prédio achou: os soltos {x, y, z}, as finas, as lâminas {x, z, alto, base} e os pendurados {x, y, z, distância}. */
	record Lote(List<int[]> soltos, int finas, List<int[]> laminas, List<int[]> pendurados) {
	}

	/** O vidro (o desenho dele muda com o estado do prédio: o Balanco não o conta como apoio). */
	static boolean vidro(Peca p) {
		return p == Peca.VIDRO_X || p == Peca.VIDRO_Z || p == Peca.VIDRO_QUEBRADO_X || p == Peca.VIDRO_QUEBRADO_Z || p == Peca.VIDRO_FUME;
	}

	/** O aço (a viga e o vergalhão: vai até ACO do apoio). */
	static boolean aco(Peca p) {
		return p == Peca.VIGA_X || p == Peca.VIGA_Y || p == Peca.VIGA_Z || p == Peca.VERGALHAO;
	}

	/**
	 * A distância de cada bloco da estrutura ao APOIO dele na camada (no índice (y·d + z)·w + x): o apoio é o bloco com o de baixo da
	 * estrutura (no y 0, todo bloco); o caminho, pelos quatro vizinhos da camada; LONGE sem caminho. A conta do Balanco sem o "fica" de baixo
	 * (o mesmo nos dois lados: o mundo e o desenho).
	 */
	static int[] distancias(boolean[] e, int w, int h, int d) {
		int[] dist = new int[w * h * d];
		int[] fila = new int[w * d];
		for (int y = 0; y < h; y++) {
			int base = y * d * w;
			int ini = 0;
			int fim = 0;
			for (int c = 0; c < w * d; c++) {
				int i = base + c;
				if (!e[i]) {
					continue;
				}
				if (y == 0 || e[i - d * w]) {
					dist[i] = 0;
					fila[fim++] = c;
				} else {
					dist[i] = LONGE;
				}
			}
			while (ini < fim) {
				int c = fila[ini++];
				int x = c % w;
				int z = c / w;
				for (int k = 0; k < 4; k++) {
					int xx = x + (k == 0 ? 1 : k == 1 ? -1 : 0);
					int zz = z + (k == 2 ? 1 : k == 3 ? -1 : 0);
					if (xx < 0 || zz < 0 || xx >= w || zz >= d) {
						continue;
					}
					int j = base + zz * w + xx;
					if (e[j] && dist[j] > dist[base + c] + 1) {
						dist[j] = dist[base + c] + 1;
						fila[fim++] = zz * w + xx;
					}
				}
			}
		}
		return dist;
	}

	/** O alto de cada coluna (o y do bloco da estrutura mais alto, sem o entulho solto da conta; 0 sem nenhum), no índice z·w + x. */
	static int[] altos(boolean[] e, Peca[] pecas, int w, int h, int d) {
		int[] alto = new int[w * d];
		for (int c = 0; c < w * d; c++) {
			for (int y = h - 1; y >= 1; y--) {
				int i = y * d * w + c;
				if (e[i] && pecas[i] != Peca.ENTULHO && pecas[i] != Peca.ENTULHO_LAJE) {
					alto[c] = y;
					break;
				}
			}
		}
		return alto;
	}

	/** A base larga de cada coluna: o maior, entre os quadrados de LARGURA × LARGURA que a contêm, do menor alto do quadrado (0 sem nenhum). */
	static int[] baseLarga(int[] alto, int w, int d) {
		int[] base = new int[w * d];
		for (int z0 = 0; z0 + LARGURA <= d; z0++) {
			for (int x0 = 0; x0 + LARGURA <= w; x0++) {
				int menor = Integer.MAX_VALUE;
				for (int z = z0; z < z0 + LARGURA; z++) {
					for (int x = x0; x < x0 + LARGURA; x++) {
						menor = Math.min(menor, alto[z * w + x]);
					}
				}
				for (int z = z0; z < z0 + LARGURA; z++) {
					for (int x = x0; x < x0 + LARGURA; x++) {
						base[z * w + x] = Math.max(base[z * w + x], menor);
					}
				}
			}
		}
		return base;
	}

	/** As colunas finas: as que sobem mais de ALTURA_DO_PEDACO acima da base larga delas. */
	static boolean[] finas(boolean[] e, Peca[] pecas, int w, int h, int d) {
		int[] alto = altos(e, pecas, w, h, d);
		int[] base = baseLarga(alto, w, d);
		boolean[] fina = new boolean[w * d];
		for (int i = 0; i < fina.length; i++) {
			fina[i] = alto[i] - base[i] > ALTURA_DO_PEDACO;
		}
		return fina;
	}

	/**
	 * Os PRÉDIOS GOLPEADOS no mundo (B a E e a parada, com o lote inteiro carregado): a conferirLote de cada um, somada em "soltos", "laminas"
	 * e "pendurados" (até 8 exemplos de cada). As células dos montes do mod Carros não contam (o monte fica em cima do piso, de propósito).
	 */
	static Map<String, Object> lotes(ServerLevel level, Rodovias r, PlantaDaMetropole planta, Plano q, Set<Long> celulasDosMontes) {
		Firme mundo = firmeDoMundo(level);
		Firme semMontes = (x, y, z) -> !celulasDosMontes.contains(BlockPos.asLong(x, y, z)) && mundo.em(x, y, z);
		int predios = 0;
		int foraDoCarregado = 0;
		int comSoltos = 0;
		int finas = 0;
		List<int[]> soltos = new ArrayList<>();
		List<int[]> laminas = new ArrayList<>();
		List<int[]> pendurados = new ArrayList<>();
		for (Corte co : q.cortes()) {
			if (!co.classe().golpe()) {
				continue;
			}
			Predio p = co.predio();
			boolean carregado = true;
			for (int cx = p.x0() >> 4; cx <= p.x1() >> 4 && carregado; cx++) {
				for (int cz = p.z0() >> 4; cz <= p.z1() >> 4 && carregado; cz++) {
					carregado = level.hasChunk(cx, cz);
				}
			}
			if (!carregado) {
				foraDoCarregado++;
				continue;
			}
			predios++;
			Lote l = conferirLote(p, r.volume(p, planta.explosoes()), semMontes, level.getMaxBuildHeight());
			comSoltos += l.soltos().isEmpty() ? 0 : 1;
			finas += l.finas();
			soltos.addAll(l.soltos());
			laminas.addAll(l.laminas());
			pendurados.addAll(l.pendurados());
		}
		Map<String, Object> s = new LinkedHashMap<>();
		s.put("predios_conferidos", predios);
		s.put("predios_fora_do_carregado", foraDoCarregado);
		s.put("predios_com_soltos", comSoltos);
		s.put("blocos", soltos.size());
		s.put("exemplos", exemplos(soltos));
		Map<String, Object> la = new LinkedHashMap<>();
		la.put("colunas_finas", finas);
		la.put("alem_da_conta", laminas.size());
		la.put("exemplos", exemplos(laminas));
		Map<String, Object> pe = new LinkedHashMap<>();
		pe.put("blocos", pendurados.size());
		pe.put("exemplos", exemplos(pendurados));
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("soltos", s);
		m.put("laminas", la);
		m.put("pendurados", pe);
		return m;
	}

	/** Até 8 exemplos (as listas dos números). */
	static List<Object> exemplos(List<int[]> l) {
		List<Object> e = new ArrayList<>();
		for (int k = 0; k < l.size() && e.size() < 8; k++) {
			e.add(Arrays.stream(l.get(k)).boxed().toList());
		}
		return e;
	}

	// ----------------------------------------------------------------------------------------------- os apoios do avião no mundo
	/** O vão que o apoio procura para baixo (blocos: o do /dd aviao contar, 8). */
	static final int FUNDO_DO_APOIO = 8;

	/**
	 * Uma peça do avião nos apoios: o papel (o da cena, "peca" ou "jogado"), o meio, as células, os chunks (as chaves do Avioes) e os carros
	 * dela (o desenho: o que o jogador vê). As seções de um GRUPO RÍGIDO (o pedaço da fuselagem com as asas, a cauda de pé com a deriva e
	 * os profundores em cima dela) são uma peça só: a deriva se apoia na seção da cauda, não no chão.
	 */
	record Apoiada(String papel, double x, double z, Set<Long> celulas, Set<Long> chunks, List<Carro> carros) {
	}

	/** Os grupos rígidos das seções (com os papéis da cena: "nariz", "cauda", "tonel_da_asa"...), as peças e os carros jogados do plano do avião. */
	static List<Apoiada> apoiadas(QuedasNaMetropole.Plano aviao) {
		List<Apoiada> l = new ArrayList<>();
		// as seções pelo meio do grupo rígido delas (o mesmo em todas as seções do grupo)
		Map<List<Double>, List<Avioes.Secao>> grupos = new LinkedHashMap<>();
		for (Avioes.Secao s : aviao.avioes().secoes()) {
			List<Double> k = s.centro() == null ? List.of(s.carro().x(), s.carro().z(), (double) s.ordem()) : Arrays.stream(s.centro()).boxed().toList();
			grupos.computeIfAbsent(k, n -> new ArrayList<>()).add(s);
		}
		for (List<Avioes.Secao> g : grupos.values()) {
			Set<String> papeis = new java.util.TreeSet<>();
			Set<Long> celulas = new HashSet<>();
			Set<Long> chunks = new HashSet<>();
			List<Carro> carros = new ArrayList<>();
			for (Avioes.Secao s : g) {
				celulas.addAll(s.celulas());
				chunks.addAll(s.chunks());
				carros.add(s.carro());
				for (QuedasNaMetropole.Posta p : aviao.medidas().onde()) {
					if (p.x() == s.carro().x() && p.z() == s.carro().z()) {
						papeis.add(p.naCena());
					}
				}
			}
			l.add(new Apoiada(papeis.isEmpty() ? "secao" : String.join("+", papeis), g.get(0).carro().x(), g.get(0).carro().z(), celulas, chunks,
					List.copyOf(carros)));
		}
		for (Avioes.PecaSolta s : aviao.avioes().pecas()) {
			l.add(new Apoiada("peca", s.carro().x(), s.carro().z(), s.celulas(), s.chunks(), List.of(s.carro())));
		}
		for (Avioes.PecaSolta s : aviao.jogados()) {
			l.add(new Apoiada("jogado", s.carro().x(), s.carro().z(), s.celulas(), s.chunks(), List.of(s.carro())));
		}
		return l;
	}

	/** O vão debaixo da célula (x, y, z): os blocos não firmes até o primeiro firme de baixo (0: apoiada); FUNDO_DO_APOIO sem nenhum até lá. */
	static int vao(Firme f, int x, int y, int z) {
		for (int k = 0; k < FUNDO_DO_APOIO; k++) {
			if (f.em(x, y - 1 - k, z)) {
				return k;
			}
		}
		return FUNDO_DO_APOIO;
	}

	/**
	 * A coluna da face de baixo PENDURADA: o vão dela a partir disto (o degrau de 1 bloco do greide, que a peça deitada inclinada passa por
	 * cima, fica; o andar cortado, de 4, não). ⚑ Proposta do agente (10/10/2026), até a medida do jogo.
	 */
	static final int PENDURADA = 2;

	/**
	 * Os APOIOS do avião no mundo PELAS CÉLULAS (a revisão da parte e, 10/10/2026; a crítica do plano, 15: "os pisos onde as peças se
	 * apoiam"; como o vão debaixo de cada apoio do /dd aviao contar): de cada grupo rígido de seções, peça e carro jogado com os chunks
	 * carregados, o VÃO de cada coluna (da célula mais baixa dele ali ao primeiro bloco firme de baixo, sem os veículos: 0 é apoiado). O vão
	 * da peça é o menor das colunas dela; a FACE DE BAIXO são as colunas com a célula mais baixa da peça: as com vão e as PENDURADAS, com vão
	 * de PENDURADA ou mais. ⛑ 11/10/2026, a primeira rodada no jogo: a célula começa no bloco em que a caixa da colisão tem meio bloco ou
	 * mais (Pegada), e a peça encostada pela BEIRA do desenho numa coluna sem célula (a laje de meio bloco, o degrau do greide), com as
	 * células todas sobre o chão de baixo, fica sem nenhuma coluna de vão 0 (a peça de 3 × 4 da cidade A, as células a 60, o asfalto a 58,
	 * encostada na faixa de pedestre de meio bloco ao lado): pelo desenho ela encosta, e o resto fica até 0,85 no ar (o contrato das cenas,
	 * o VAO_DA_PECA; a peça apoiada pelo centro de massa do mod Carros, a Regra.PECA_APOIADA, a tira). Fica como a medida (o
	 * "pelas_celulas"); o esperado é o pelo desenho (apoiosPeloDesenho).
	 */
	static Map<String, Object> apoiosPelasCelulas(Firme f, List<Apoiada> pecas, Predicate<Apoiada> carregada) {
		int conferidas = 0;
		int fora = 0;
		int comVao = 0;
		int face = 0;
		int faceComVao = 0;
		int penduradas = 0;
		int maior = 0;
		List<Object> exemplos = new ArrayList<>();
		for (Apoiada a : pecas) {
			if (!carregada.test(a)) {
				fora++;
				continue;
			}
			conferidas++;
			Map<Long, Integer> baixo = new HashMap<>();
			int menorY = Integer.MAX_VALUE;
			for (long k : a.celulas()) {
				baixo.merge(chave(BlockPos.getX(k), BlockPos.getZ(k)), BlockPos.getY(k), Math::min);
				menorY = Math.min(menorY, BlockPos.getY(k));
			}
			int menorVao = Integer.MAX_VALUE;
			int aqui = 0;
			int[] pior = null;
			for (Map.Entry<Long, Integer> e : baixo.entrySet()) {
				int x = (int) (e.getKey() >> 32);
				int z = (int) (long) e.getKey();
				int v = vao(f, x, e.getValue(), z);
				menorVao = Math.min(menorVao, v);
				if (e.getValue() == menorY) {
					face++;
					faceComVao += v > 0 ? 1 : 0;
					if (v >= PENDURADA) {
						aqui++;
						if (pior == null || v > pior[3]) {
							pior = new int[] {x, e.getValue(), z, v};
						}
					}
				}
			}
			if (menorVao == Integer.MAX_VALUE) {
				continue;
			}
			penduradas += aqui;
			comVao += menorVao > 0 ? 1 : 0;
			maior = Math.max(maior, menorVao);
			if ((menorVao > 0 || aqui > 0) && exemplos.size() < 8) {
				Map<String, Object> ex = new LinkedHashMap<>();
				ex.put("papel", a.papel());
				ex.put("meio", ponto(a.x(), a.z()));
				ex.put("vao", menorVao);
				ex.put("colunas_penduradas", aqui);
				ex.put("a_mais_pendurada", pior == null ? null : Arrays.stream(pior).boxed().toList());
				exemplos.add(ex);
			}
		}
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("pecas_conferidas", conferidas);
		m.put("pecas_fora_do_carregado", fora);
		m.put("pecas_com_vao", comVao);
		m.put("maior_vao", maior);
		m.put("colunas_da_face", face);
		m.put("colunas_da_face_com_vao", faceComVao);
		m.put("colunas_da_face_penduradas", penduradas);
		m.put("exemplos", exemplos);
		return m;
	}

	/** A superfície do mundo: o y do topo da colisão do bloco firme mais alto em ou abaixo de y na coluna (NaN sem nenhum até FUNDO_DO_APOIO). */
	interface Superficie {
		double em(int x, double y, int z);
	}

	/** A superfície do mundo lido: o bloco firme (nem ar, nem planta, nem veículo) e o alto da colisão dele (a laje de baixo, meio bloco). */
	static Superficie superficieDoMundo(ServerLevel level) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		return (x, y, z) -> {
			int y0 = (int) Math.floor(y - 1e-9);
			for (int k = 0; k <= FUNDO_DO_APOIO; k++) {
				BlockState s = level.getBlockState(pos.set(x, y0 - k, z));
				if (s.isAir() || s.canBeReplaced() || veiculo(s)) {
					continue;
				}
				VoxelShape forma = s.getCollisionShape(level, pos);
				if (!forma.isEmpty()) {
					return y0 - k + forma.max(Direction.Axis.Y);
				}
			}
			return Double.NaN;
		};
	}

	/**
	 * O desenho mais longe do chão que conta como ENCOSTADO (blocos: o vão do apoio das cenas, 0,05, mais a quantização do chão e a
	 * ENTERRADA). ⚑ Proposta do agente (11/10/2026).
	 */
	static final double ENCOSTADO = 0.1;

	/**
	 * Os APOIOS do avião no mundo PELO DESENHO (11/10/2026, a primeira rodada no jogo: o que o jogador vê, pela regra com que as cenas apoiam
	 * cada objeto, o CenasDosAvioes.peloDesenho): de cada grupo rígido de seções, peça e carro jogado com os chunks carregados, o ponto mais
	 * baixo do desenho em cada coluna contra a superfície do mundo debaixo dele (a laje de meio bloco conta meio). O VÃO da peça é o menor
	 * das colunas: a peça pairando (nenhuma coluna a até ENCOSTADO; o esperado, 0 peças com vão); a FACE DE BAIXO são as colunas com o
	 * desenho a até meio bloco do ponto mais baixo dele: as com vão (a medida: o degrau de meio bloco da laje entra) e as PENDURADAS, com o
	 * vão além do contrato das cenas (Avioes.VAO_DA_PECA, 0,85, mais ENCOSTADO: a seção pendurada sobre um piso cortado, o carro sobre o
	 * buraco da pista; o esperado, 0). O maior vão em blocos, com até 8 exemplos.
	 */
	static Map<String, Object> apoiosPeloDesenho(Superficie s, List<Apoiada> pecas, Predicate<Apoiada> carregada) {
		int conferidas = 0;
		int fora = 0;
		int comVao = 0;
		int face = 0;
		int faceComVao = 0;
		int penduradas = 0;
		double maior = 0;
		List<Object> exemplos = new ArrayList<>();
		for (Apoiada a : pecas) {
			if (!carregada.test(a)) {
				fora++;
				continue;
			}
			double[] d = Avioes.desenhoNoMundo(a.carros());
			if (d.length == 0) {
				continue;
			}
			conferidas++;
			Map<Long, Double> menor = new HashMap<>();
			double baixo = Double.MAX_VALUE;
			for (int i = 0; i < d.length; i += 3) {
				menor.merge(chave((int) Math.floor(d[i]), (int) Math.floor(d[i + 2])), d[i + 1], Math::min);
				baixo = Math.min(baixo, d[i + 1]);
			}
			double apoio = Double.MAX_VALUE;
			int aqui = 0;
			double[] pior = null;
			for (Map.Entry<Long, Double> e : menor.entrySet()) {
				int x = (int) (e.getKey() >> 32);
				int z = (int) (long) e.getKey();
				double y = e.getValue();
				double sup = s.em(x, y, z);
				double vao = Double.isNaN(sup) ? FUNDO_DO_APOIO : y - sup;
				apoio = Math.min(apoio, vao);
				if (y < baixo + 0.5) {
					face++;
					faceComVao += vao > ENCOSTADO ? 1 : 0;
					if (vao > Avioes.VAO_DA_PECA + ENCOSTADO) {
						aqui++;
						if (pior == null || vao > pior[3]) {
							pior = new double[] {x, y, z, vao};
						}
					}
				}
			}
			penduradas += aqui;
			comVao += apoio > ENCOSTADO ? 1 : 0;
			maior = Math.max(maior, apoio);
			if ((apoio > ENCOSTADO || aqui > 0) && exemplos.size() < 8) {
				Map<String, Object> ex = new LinkedHashMap<>();
				ex.put("papel", a.papel());
				ex.put("meio", ponto(a.x(), a.z()));
				ex.put("vao", arred(apoio, 0.01));
				ex.put("colunas_penduradas", aqui);
				ex.put("a_mais_pendurada", pior == null ? null : List.of((int) pior[0], arred(pior[1], 0.01), (int) pior[2], arred(pior[3], 0.01)));
				exemplos.add(ex);
			}
		}
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("pecas_conferidas", conferidas);
		m.put("pecas_fora_do_carregado", fora);
		m.put("pecas_com_vao", comVao);
		m.put("maior_vao", arred(maior, 0.01));
		m.put("colunas_da_face", face);
		m.put("colunas_da_face_com_vao", faceComVao);
		m.put("colunas_da_face_penduradas", penduradas);
		m.put("exemplos", exemplos);
		return m;
	}

	/**
	 * Os MONTES DO AVIÃO no mundo (as colunas dos montes de meio cobrir do mod Carros, que o núcleo deixa de fora): o topo do mundo (sem os
	 * veículos) é o monte (posto) ou o chão debaixo dele (o monte não coube: a célula de um veículo, o de baixo sem face firme); outro topo é
	 * diferente (o esperado, 0).
	 */
	static Map<String, Object> montesDoAviao(ServerLevel level, QuedasNaMetropole.Plano aviao) {
		int colunas = 0;
		int postos = 0;
		int diferentes = 0;
		List<Object> exemplos = new ArrayList<>();
		for (QuedasNaMetropole.Monte k : aviao.montes()) {
			if (!level.hasChunk(k.x() >> 4, k.z() >> 4)) {
				continue;
			}
			colunas++;
			int t = IrNaQueda.topoNoMundo(level, k.x(), k.z());
			postos += t == k.y() ? 1 : 0;
			if (t != k.y() && t != k.y() - 1) {
				diferentes++;
				if (exemplos.size() < 8) {
					exemplos.add(Map.of("x", k.x(), "z", k.z(), "monte", k.y(), "mundo", t));
				}
			}
		}
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("colunas", colunas);
		m.put("postos", postos);
		m.put("diferentes", diferentes);
		m.put("exemplos", exemplos);
		return m;
	}

	/** O resumo de uma linha para o chat (o /dd metropole queda contar e o /dd aviao contar). */
	static String resumo(Map<String, Object> contagem) {
		Map<?, ?> t = (Map<?, ?>) contagem.get("total");
		return String.format(Locale.ROOT, "%s quedas nas metrópoles (%s sorteadas sem lugar); no mundo, o núcleo %s de %s colunas diferentes, os montes %s de %s, "
				+ "os montes do avião %s de %s, %s blocos de fluido ou fogo na queda (%s naturais na caixa), %s entidades, %s blocos soltos, %s lâminas e %s "
				+ "blocos pendurados além da conta, %s de %s peças do avião com vão e %s de %s colunas da face de baixo penduradas (pelo desenho); %s carros "
				+ "tirados e %s jogados; %s seções do avião",
				t.get("quedas"), t.get("sorteadas_sem_lugar"), num(t, "no_mundo.nucleo.diferentes"), num(t, "no_mundo.nucleo.colunas"),
				num(t, "no_mundo.montes.diferentes"), num(t, "no_mundo.montes.colunas"), num(t, "no_mundo.montes_do_aviao.diferentes"),
				num(t, "no_mundo.montes_do_aviao.colunas"), num(t, "no_mundo.fluidos_e_fogo.blocos"), num(t, "no_mundo.fluidos_naturais.blocos"),
				num(t, "no_mundo.entidades.entidades"),
				num(t, "no_mundo.soltos.blocos"), num(t, "no_mundo.laminas.alem_da_conta"), num(t, "no_mundo.pendurados.blocos"),
				num(t, "no_mundo.apoios.pecas_com_vao"), num(t, "no_mundo.apoios.pecas_conferidas"), num(t, "no_mundo.apoios.colunas_da_face_penduradas"),
				num(t, "no_mundo.apoios.colunas_da_face"), num(t, "carros.tirados"), num(t, "carros.jogados"), num(t, "aviao.secoes"));
	}

	private static Object num(Map<?, ?> t, String chave) {
		Object v = t.get(chave);
		return v == null ? 0 : v;
	}
}
