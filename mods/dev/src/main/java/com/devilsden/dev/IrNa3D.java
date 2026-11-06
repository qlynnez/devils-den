package com.devilsden.dev;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import com.devilsden.carros.Trens;
import com.devilsden.decoracao.Ambiente;
import com.devilsden.decoracao.Comodos;
import com.devilsden.decoracao.Interiores;
import com.devilsden.decoracao.Interiores3D;
import com.devilsden.decoracao.Mobiliar;
import com.devilsden.decoracao.Mobilia;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * A câmera e a contagem da FRENTE 3D DA DECORAÇÃO PARTE 3 (a onda 3, 05/11/2026; a decoração de dentro: o comércio, a casa, a obra, a praça
 * e a escola; proposta do agente):
 * <pre>
 * /dd decoracao3d origem X Z                       a origem fixa das buscas (sem ela, onde o jogador está)
 * /dd decoracao3d ir COISA INDICE VISTA DIST ALT   a câmera a DIST da INDICE-ésima COISA mais perto da origem, ALT acima dela
 * /dd decoracao3d contar RAIO                      quantas de cada coisa a até RAIO (no log e no chat)
 * /dd decoracao3d vitrine | vitrine ver N K        o tablado com uma fileira por bloco novo (VitrineDa3D); a câmera na janela K da fileira N
 * </pre>
 * As COISAS são as linhas da 3D (e as variantes que as definem): no COMÉRCIO, a padaria, o açougue e o material de construção (as caras
 * novas), o balcão refrigerado, o forno, o manequim desmontado, as cédulas do cofre, do pé do caixa eletrônico e dos caixas, a churrascaria e o
 * rastro do mercado saqueado; na CASA, o quintal, a varanda larga, a laje, o quarto de criança, o armário aéreo, a rede (na sala e na
 * varanda), a cadeira de fio (e a da calçada da vila), a churrasqueira, o baú e os brinquedos; na OBRA, os restos no muro, a obra com a
 * betoneira, o carrinho de mão e o material; na PRAÇA E NA ESCOLA, a quadra e o pátio (a base 5), o parquinho quebrado, o coreto com as
 * estantes, o carrinho ambulante da praça e o da frente da escola, e a cena das bandeirinhas. As buscas alargam a 2.000, 6.000, 16.000 e
 * 32.000 blocos; as cidades mais perto primeiro, até bastar.
 */
final class IrNa3D {
	static final List<String> COISAS = List.of("padaria", "acougue", "material_de_construcao", "balcao_refrigerado", "forno", "manequim",
			"cofre", "caixa_eletronico", "cedulas_caixas", "churrascaria", "rastro", "quintal", "varanda", "laje", "quarto_de_crianca",
			"armario_aereo", "rede", "rede_varanda", "cadeira_de_fio", "cadeira_calcada", "churrasqueira", "bau", "brinquedos", "restos", "obra",
			"betoneira", "carrinho_de_mao", "material_de_obra", "quadra", "patio", "parquinho", "coreto", "ambulante_praca", "ambulante_escola",
			"bandeirinhas");
	static final int[] ALCANCES = {2000, 6000, 16000, 32000};
	private static final List<String> VISTAS = List.of("lado", "outro_lado", "frente", "tras", "diagonal", "diagonal_tras", "cima");
	/** As cidades guardadas (os achados de cada uma: a conta é de uma vez). */
	private static final int CIDADES = 8;
	/** A origem fixa das buscas (a lição da 2A: a busca não anda com a câmera); null, a posição de quem chama. */
	static volatile int[] origem;

	private IrNa3D() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		var ir = Commands.literal("ir");
		for (String coisa : COISAS) {
			ir.then(Commands.literal(coisa).then(Commands.argument("indice", IntegerArgumentType.integer(0, 500)).then(Commands.argument("vista",
					StringArgumentType.word()).then(Commands.argument("distancia", IntegerArgumentType.integer(0, 600)).then(Commands.argument("altura",
							IntegerArgumentType.integer(-20, 400)).executes(c -> ir(c, coisa)))))));
		}
		dispatcher.register(Commands.literal("dd").then(Commands.literal("decoracao3d").then(ir)
				.then(Commands.literal("contar").then(Commands.argument("raio", IntegerArgumentType.integer(64, 32000)).executes(IrNa3D::contar)))
				.then(Commands.literal("origem").then(Commands.argument("x", IntegerArgumentType.integer()).then(Commands.argument("z",
						IntegerArgumentType.integer()).executes(c -> {
							origem = new int[] {IntegerArgumentType.getInteger(c, "x"), IntegerArgumentType.getInteger(c, "z")};
							c.getSource().sendSuccess(() -> Component.literal("[dd] decoracao3d: a origem em " + origem[0] + ", " + origem[1]), false);
							return 1;
						})))).then(Commands.literal("vitrine").executes(VitrineDa3D::vitrine).then(Commands.literal("ver").then(Commands.argument("n",
								IntegerArgumentType.integer(0, 40)).then(Commands.argument("k", IntegerArgumentType.integer(0, 12)).executes(VitrineDa3D::ver)))))));
	}

	private static IrNaCampanha.Achado achado(double x, double y, double z, int rumo, String texto) {
		return new IrNaCampanha.Achado(new double[] {x + 0.5, y, z + 0.5}, IrNaRua3R.yawDoRumo(rumo), texto, 0);
	}

	// ============================================================================================ o que cada prédio tem

	/** Um achado da 3D num prédio: a coisa, o móvel que a mostra, o de onde. */
	record DaCidade(String coisa, Interiores.Movel movel, String de) {
	}

	private static final Map<Long, List<DaCidade>> GUARDADAS = new LinkedHashMap<>(16, 0.75F, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<Long, List<DaCidade>> mais) {
			return this.size() > CIDADES;
		}
	};

	/** Os tipos de prédio que a 3D toca (os outros não são lidos). */
	private static final Set<Predio.Tipo> DA_3D = java.util.EnumSet.of(Predio.Tipo.CASA, Predio.Tipo.SOBRADO, Predio.Tipo.EDIFICIO,
			Predio.Tipo.ESQUELETO, Predio.Tipo.MURO, Predio.Tipo.PRACA, Predio.Tipo.PARQUE, Predio.Tipo.ESCOLA, Predio.Tipo.BANCO, Predio.Tipo.LOJA,
			Predio.Tipo.MERCADO, Predio.Tipo.SHOPPING, Predio.Tipo.FEIRA, Predio.Tipo.CONVENIENCIA, Predio.Tipo.FARMACIA);

	/** O cômodo do móvel (o índice no Interiores.comodos), ou -1. */
	private static int comodoDe(Predio p, List<Comodos.Comodo> comodos, Interiores.Movel m) {
		for (int k = 0; k < comodos.size(); k++) {
			Comodos.Comodo c = comodos.get(k);
			if ((m.y() == p.piso() + c.y || m.y() == p.piso() + c.y + 2 || m.y() == p.piso() + c.y + 1) && c.contem(m.x() - p.x0(), m.z() - p.z0())) {
				return k;
			}
		}
		return -1;
	}

	/** Os achados da 3D de um prédio (conta pura: o Mobiliado guardado do Mobiliar e a calçada da frente). */
	static List<DaCidade> doPredio(Rodovias r, Planta planta, Predio p) {
		List<DaCidade> l = new ArrayList<>();
		if (!DA_3D.contains(p.tipo())) {
			return l;
		}
		Interiores.Mobiliado mob = Mobiliar.mobiliadoDoPredio(r, planta, p);
		Volume v = r.volume(p, planta.explosoes());
		List<Comodos.Comodo> comodos = Interiores.comodos(p, v);
		String tipo = p.tipo().name().toLowerCase(Locale.ROOT);
		java.util.Set<String> vistos = new java.util.HashSet<>();
		for (Interiores.Movel m : mob.moveis()) {
			int k = comodoDe(p, comodos, m);
			Ambiente am = k >= 0 && k < mob.ambientes().size() ? mob.ambientes().get(k) : Ambiente.NENHUM;
			Comodos.Comodo c = k >= 0 ? comodos.get(k) : null;
			for (String coisa : coisasDoMovel(m, am, c, mob)) {
				// um achado de cada coisa por prédio (o primeiro móvel dela)
				if (vistos.add(coisa)) {
					l.add(new DaCidade(coisa, m, tipo + " " + am.name().toLowerCase(Locale.ROOT)));
				}
			}
		}
		for (Interiores.Movel m : Interiores3D.daCalcada(r, planta, p, mob)) {
			String coisa = m.mobilia() == Mobilia.CARRINHO_AMBULANTE ? "ambulante_escola" : m.mobilia() == Mobilia.CADEIRA_DE_FIO ? "cadeira_calcada"
					: "rastro";
			if (vistos.add(coisa)) {
				l.add(new DaCidade(coisa, m, tipo + " calçada da frente"));
			}
		}
		return l;
	}

	/** As coisas que o móvel mostra (no ambiente dele). */
	static List<String> coisasDoMovel(Interiores.Movel m, Ambiente am, Comodos.Comodo c, Interiores.Mobiliado mob) {
		List<String> l = new ArrayList<>();
		Mobilia mo = m.mobilia();
		switch (am) {
			// a cara nova pelo que a define (a câmera olha para ele, não para o lixo do chão): o forno, o balcão refrigerado, as pilhas
			case PADARIA -> {
				if (mo == Mobilia.FORNO_DE_PADARIA) {
					l.add("padaria");
				}
			}
			case ACOUGUE -> {
				if (mo == Mobilia.BALCAO_REFRIGERADO) {
					l.add("acougue");
				}
			}
			case MATERIAL_DE_CONSTRUCAO -> {
				if (mo == Mobilia.MATERIAL_DE_OBRA) {
					l.add("material_de_construcao");
				}
			}
			case QUINTAL -> l.add("quintal");
			case VARANDA -> l.add("varanda");
			case LAJE_DA_CASA -> l.add("laje");
			case QUARTO_DE_CRIANCA -> l.add("quarto_de_crianca");
			case RESTOS -> l.add("restos");
			case OBRA -> l.add("obra");
			case QUADRA -> l.add("quadra");
			case PATIO_DA_ESCOLA -> l.add("patio");
			case CORETO -> {
				if (mo == Mobilia.ESTANTE_DE_PARTITURA) {
					l.add("coreto");
				}
			}
			default -> {
			}
		}
		switch (mo) {
			case BALCAO_REFRIGERADO -> l.add("balcao_refrigerado");
			case FORNO_DE_PADARIA -> l.add("forno");
			case MANEQUIM_DESMONTADO -> l.add("manequim");
			case CEDULAS_ESPALHADAS -> {
				if (am == Ambiente.COFRE) {
					l.add(c != null && c.piso[c.celulas[0]] == Peca.CALCADA ? "caixa_eletronico" : "cofre");
				} else {
					l.add("cedulas_caixas");
				}
			}
			case CHURRASQUEIRA -> l.add(am == Ambiente.RESTAURANTE || am == Ambiente.BAR ? "churrascaria" : "churrasqueira");
			case ARMARIO_AEREO -> l.add("armario_aereo");
			case REDE_DE_DORMIR -> l.add(am == Ambiente.VARANDA ? "rede_varanda" : "rede");
			case CADEIRA_DE_FIO -> l.add("cadeira_de_fio");
			case BAU_DE_BRINQUEDOS -> l.add("bau");
			case BRINQUEDOS_NO_CHAO -> l.add("brinquedos");
			case BETONEIRA -> l.add("betoneira");
			case CARRINHO_DE_MAO -> l.add("carrinho_de_mao");
			case MATERIAL_DE_OBRA -> l.add("material_de_obra");
			case CARRINHO_AMBULANTE -> l.add("ambulante_praca");
			case BANDEIRINHAS -> {
				if (mob.cena() == Interiores.Cena.BANDEIRINHAS) {
					l.add("bandeirinhas");
				}
			}
			case BALANCO, ESCORREGADOR, GANGORRA -> {
				if (m.variante() > 0) {
					l.add("parquinho");
				}
			}
			default -> {
			}
		}
		return l;
	}

	/** Os achados de uma cidade (todos os prédios), feitos uma vez e guardados. */
	static List<DaCidade> daCidade(Rodovias r, Povoado c) {
		synchronized (GUARDADAS) {
			List<DaCidade> l = GUARDADAS.get(c.semente());
			if (l != null) {
				return l;
			}
		}
		List<DaCidade> l = new ArrayList<>();
		Planta planta = c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c) : r.planta(c);
		for (Predio p : planta.predios()) {
			l.addAll(doPredio(r, planta, p));
		}
		List<DaCidade> pronta = List.copyOf(l);
		synchronized (GUARDADAS) {
			GUARDADAS.put(c.semente(), pronta);
		}
		return pronta;
	}

	// ============================================================================================ a busca

	/** As coisas a até 'raio' de (px, pz), da mais perto para a mais longe (as cidades mais perto primeiro, até bastar). */
	static List<IrNaCampanha.Achado> achar(Rodovias r, String coisa, int px, int pz, int raio, int bastam) {
		List<IrNaCampanha.Achado> saida = new ArrayList<>();
		List<Povoado> cidades = new ArrayList<>();
		for (Povoado no : r.povoados().nosPerto(px, pz, raio / Povoados.CELULA_VILA + 1)) {
			boolean serve = no.tipo() == Povoados.Tipo.METROPOLE || no.tipo() == Povoados.Tipo.VILA;
			if (serve && no.distancia(px, pz) <= raio + no.raio()) {
				cidades.add(no);
			}
		}
		cidades.sort((a, b) -> Double.compare(a.distancia(px, pz), b.distancia(px, pz)));
		for (Povoado c : cidades) {
			if (saida.size() >= bastam && c.distancia(px, pz) - c.raio() > saida.get(bastam - 1).distancia()) {
				break;
			}
			String nome = (c.tipo() == Povoados.Tipo.METROPOLE ? "a metrópole " : "a vila ") + c.x() + ", " + c.z();
			for (DaCidade d : daCidade(r, c)) {
				if (!d.coisa().equals(coisa)) {
					continue;
				}
				Interiores.Movel m = d.movel();
				double dist = Math.hypot(m.x() + 0.5 - px, m.z() + 0.5 - pz);
				if (dist <= raio) {
					// o de parede (o armário aéreo) fica no bloco de cima do piso: a câmera olha para ele, não para o chão
					int y = m.mobilia().naParede() && !m.mobilia().noChaoNaVariante(m.variante()) ? m.y() + 1 : m.y();
					IrNaCampanha.Achado a = achado(m.x(), y, m.z(), m.rumo(), m.mobilia().id() + " " + m.variante() + " (" + d.de() + ", " + nome + ")");
					saida.add(new IrNaCampanha.Achado(a.ponto(), a.rumo(), a.texto(), dist));
				}
			}
			saida.sort((a, b) -> Double.compare(a.distancia(), b.distancia()));
		}
		return saida;
	}

	/** A busca que alarga até achar o INDICE-ésimo (o que o comando e o teste usam). */
	static List<IrNaCampanha.Achado> nasBuscas(Rodovias r, String coisa, int px, int pz, int indice) {
		List<IrNaCampanha.Achado> achados = List.of();
		for (int raio : ALCANCES) {
			achados = achar(r, coisa, px, pz, raio, indice + 1);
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
			String falha = "[dd] decoracao3d: só há " + achados.size() + " (" + coisa + ")";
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
		int altura = IntegerArgumentType.getInteger(ctx, "altura");
		ServerLevel level = jogador.serverLevel();
		double alvoY = a.ponto()[1] + 0.4;
		// a câmera não atravessa a parede nem o pilar: anda do alvo para o lado da vista, subindo junto, e para antes do primeiro bloco que
		// não é ar na altura do corpo ou do olho; no mínimo a 1,2. Dentro do cômodo (a parede perto), o melhor dos oito rumos em volta (o mais
		// livre; a vista pedida no empate): a câmera dentro, de longe o bastante para ver a peça inteira (06/11/2026, a 1ª rodada da 3D)
		double t = livre(level, a.ponto(), para, vista.equals("cima"), distancia, altura, alvoY);
		if (!vista.equals("cima") && t < distancia - 0.3) {
			for (int k = 0; k < 8; k++) {
				double ang = Math.PI / 4 * k;
				double[] p = {f[0] * Math.cos(ang) + d[0] * Math.sin(ang), f[1] * Math.cos(ang) + d[1] * Math.sin(ang)};
				double tp = livre(level, a.ponto(), p, false, distancia, altura, alvoY);
				if (tp > t + 0.4) {
					t = tp;
					para = p;
				}
			}
		}
		double camX = a.ponto()[0] + para[0] * (vista.equals("cima") ? 0 : t);
		double camZ = a.ponto()[2] + para[1] * (vista.equals("cima") ? 0 : t);
		double camY = vista.equals("cima") ? alvoY + t : alvoY + altura * Math.min(1, t / Math.max(1, distancia));
		double horizontal = Math.hypot(a.ponto()[0] - camX, a.ponto()[2] - camZ);
		float pitch = vista.equals("cima") ? 89.9F : (float) Math.toDegrees(Math.atan2(camY + 1.62 - alvoY, Math.max(0.01, horizontal)));
		float yaw = vista.equals("cima") ? a.rumo() : (float) Math.toDegrees(Math.atan2(-(a.ponto()[0] - camX), a.ponto()[2] - camZ));
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(level, camX, camY, camZ, yaw, pitch);
		String texto = String.format(Locale.ROOT, "[dd] decoracao3d (%s) %d: %s; em (%.1f, %.1f, %.1f), %.0f blocos da origem", coisa, indice, a.texto(),
				a.ponto()[0], a.ponto()[1], a.ponto()[2], a.distancia());
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/** A distância livre do alvo no rumo 'para' (até 'distancia'; a câmera sobe junto até 'altura'), no mínimo 1,2. */
	private static double livre(ServerLevel level, double[] ponto, double[] para, boolean cima, int distancia, int altura, double alvoY) {
		double t = cima ? altura : distancia;
		for (double q = 0.6; q <= t + 1e-9; q += 0.2) {
			double x = ponto[0] + para[0] * (cima ? 0 : q);
			double z = ponto[2] + para[1] * (cima ? 0 : q);
			double y = cima ? alvoY + q : alvoY + altura * q / Math.max(1e-9, t);
			if (q >= 1.2 && (cheio(level, x, y, z) || cheio(level, x, y + 1.0, z) || cheio(level, x, y + 1.62, z))) {
				return q - 0.2;
			}
		}
		return t;
	}

	/** O bloco da posição (x, y, z) do mundo não é ar (o que tapa a câmera)? */
	private static boolean cheio(ServerLevel level, double x, double y, double z) {
		return !level.getBlockState(net.minecraft.core.BlockPos.containing(x, y, z)).isAir();
	}

	private static int contar(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		Rodovias r = Rodovias.de(fonte.getLevel());
		int[] o = origem != null ? origem : new int[] {(int) Math.floor(fonte.getPosition().x), (int) Math.floor(fonte.getPosition().z)};
		Map<String, Integer> n = new TreeMap<>();
		Map<String, String> maisPerto = new TreeMap<>();
		for (String coisa : COISAS) {
			List<IrNaCampanha.Achado> l = achar(r, coisa, o[0], o[1], raio, Integer.MAX_VALUE);
			n.put(coisa, l.size());
			if (!l.isEmpty()) {
				IrNaCampanha.Achado a = l.get(0);
				maisPerto.put(coisa, String.format(Locale.ROOT, "(%.0f, %.0f, %.0f) a %.0f", a.ponto()[0], a.ponto()[1], a.ponto()[2], a.distancia()));
			}
		}
		String texto = String.format(Locale.ROOT, "[dd] decoracao3d a até %d de (%d, %d): %s; as mais perto %s", raio, o[0], o[1], n, maisPerto);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
