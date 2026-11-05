package com.devilsden.dev;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import com.devilsden.carros.Trens;
import com.devilsden.decoracao.Ambiente;
import com.devilsden.decoracao.Industria3I;
import com.devilsden.decoracao.Interiores;
import com.devilsden.decoracao.InterioresDaIndustria;
import com.devilsden.decoracao.LixoNasRuas;
import com.devilsden.decoracao.Metro3I;
import com.devilsden.decoracao.Mobilia;
import com.devilsden.decoracao.Rua3I;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDoMetro;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.industria.IndustriasDoMundo;
import com.devilsden.ruinas.industria.PlantaDaIndustria;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.presidio.PlantaDoPresidio;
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
 * A câmera e a contagem da FRENTE 3I DA DECORAÇÃO PARTE 3 (a onda 3, 05/11/2026; a indústria por dentro, o lixo de verdade da rua, o metrô;
 * proposta do agente):
 * <pre>
 * /dd decoracao3i origem X Z                       a origem fixa das buscas (sem ela, onde o jogador está)
 * /dd decoracao3i ir COISA INDICE VISTA DIST ALT   a câmera a DIST da INDICE-ésima COISA mais perto da origem, ALT acima dela
 * /dd decoracao3i contar RAIO                      quantas de cada coisa a até RAIO (no log e no chat)
 * /dd decoracao3i vitrine | vitrine ver N K        o tablado com uma fileira por bloco novo (VitrineDa3I); a câmera na janela K da fileira N
 * </pre>
 * As COISAS: as da INDÚSTRIA (a usinagem com a prensa e o posto de solda, cada peça e a variante que a define, o andar caído, o dominó, o
 * galpão com os dois, o turno interrompido, o relógio de ponto na parede, o arrancado e os cartões no chão, a placa de segurança); as da
 * RUA (as mesas na calçada e o guarda-sol, os focos da porta, o bota-fora, a sacola, a folha e o lixo acumulado em cada apoio, o ponto de
 * ônibus, a banca, os móveis da barricada; o saco que o mundo troca pelo rasgado e o guarda-chuva e o calçado perdidos na calçada, do lixo
 * da cota); a do PRESÍDIO (a sacola na concertina); as do METRÔ (o abrigo, o pé da escada, o copo e o
 * perdido da plataforma). As buscas alargam: a indústria e o presídio a 4.000, 16.000 e 32.000; a cidade e o metrô a 2.000, 6.000 e
 * 16.000 (as raras até 32.000); a cidade mais perto primeiro, até bastar.
 */
final class IrNa3I {
	static final List<String> DA_INDUSTRIA = List.of("usinagem", "prensa", "prensa_sem_correia", "posto_de_solda", "cortina_rasgada", "esteira",
			"esteira_faltando", "epis", "andar_caido", "domino", "galpao_desabado", "turno", "relogio", "relogio_arrancado", "cartoes_no_chao", "placa");
	static final List<String> DA_RUA = List.of("mesas", "guarda_sol", "guarda_sol_caido", "guarda_sol_na_mesa", "casco", "copo_lanchonete", "embalagem",
			"bota_fora", "colchao_em_pe", "sacola_grade", "sacola_cheia", "sacola_tronco", "sacola_muro", "acumulado_fachada", "acumulado_grade",
			"acumulado_abrigo", "folha_grade", "folha_vidro", "folha_poste", "copo_ponto", "banca", "barricada_moveis", "saco_rasgado",
			"guarda_chuva_calcada", "calcado_calcada");
	static final List<String> DO_PRESIDIO = List.of("sacola_concertina");
	static final List<String> DO_METRO = List.of("abrigo_metro", "acumulado_escada", "copo_metro", "perdido_metro");
	static final int[] ALCANCES_LONGE = {4000, 16000, 32000};
	static final int[] ALCANCES = {2000, 6000, 16000};
	static final int[] ALCANCES_RAROS = {2000, 6000, 16000, 32000};
	private static final List<String> VISTAS = List.of("lado", "outro_lado", "frente", "tras", "diagonal", "diagonal_tras", "cima");
	/** As cidades guardadas (os itens da rua de cada uma: a conta é de uma vez). */
	private static final int CIDADES = 8;
	/** A origem fixa das buscas (a lição da 2A: a busca não anda com a câmera); null, a posição de quem chama. */
	static volatile int[] origem;

	private IrNa3I() {
	}

	static List<String> todas() {
		List<String> l = new ArrayList<>(DA_INDUSTRIA);
		l.addAll(DA_RUA);
		l.addAll(DO_PRESIDIO);
		l.addAll(DO_METRO);
		return l;
	}

	/** As raras (a busca vai até 32.000). */
	static boolean rara(String coisa) {
		return List.of("bota_fora", "colchao_em_pe", "barricada_moveis", "sacola_muro", "sacola_tronco", "sacola_cheia", "abrigo_metro", "domino",
				"galpao_desabado", "turno", "guarda_sol_caido", "guarda_sol_na_mesa", "folha_vidro").contains(coisa);
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		var ir = Commands.literal("ir");
		for (String coisa : todas()) {
			ir.then(Commands.literal(coisa).then(Commands.argument("indice", IntegerArgumentType.integer(0, 500)).then(Commands.argument("vista",
					StringArgumentType.word()).then(Commands.argument("distancia", IntegerArgumentType.integer(0, 600)).then(Commands.argument("altura",
							IntegerArgumentType.integer(-20, 400)).executes(c -> ir(c, coisa)))))));
		}
		dispatcher.register(Commands.literal("dd").then(Commands.literal("decoracao3i").then(ir)
				.then(Commands.literal("contar").then(Commands.argument("raio", IntegerArgumentType.integer(64, 32000)).executes(IrNa3I::contar)))
				.then(Commands.literal("origem").then(Commands.argument("x", IntegerArgumentType.integer()).then(Commands.argument("z",
						IntegerArgumentType.integer()).executes(c -> {
							origem = new int[] {IntegerArgumentType.getInteger(c, "x"), IntegerArgumentType.getInteger(c, "z")};
							c.getSource().sendSuccess(() -> Component.literal("[dd] decoracao3i: a origem em " + origem[0] + ", " + origem[1]), false);
							return 1;
						})))).then(Commands.literal("vitrine").executes(VitrineDa3I::vitrine).then(Commands.literal("ver").then(Commands.argument("n",
								IntegerArgumentType.integer(0, 40)).then(Commands.argument("k", IntegerArgumentType.integer(0, 10)).executes(VitrineDa3I::ver)))))));
	}

	private static IrNaCampanha.Achado achado(double x, double y, double z, int rumo, String texto) {
		return new IrNaCampanha.Achado(new double[] {x + 0.5, y, z + 0.5}, IrNaRua3R.yawDoRumo(rumo), texto, 0);
	}

	// ============================================================================================ a indústria
	/** As coisas da indústria num distrito (os lotes e a entrada). */
	static List<IrNaCampanha.Achado> noDistrito(PlantaDaIndustria p, String coisa) {
		List<IrNaCampanha.Achado> l = new ArrayList<>();
		String onde = "o distrito da metrópole " + p.sitio().cidade().x() + ", " + p.sitio().cidade().z();
		int turno = Industria3I.loteDoTurno(p);
		List<Object[]> obras = new ArrayList<>();
		obras.add(new Object[] {p.entrada(), InterioresDaIndustria.DeQue.ENTRADA, 0.6, false, "a entrada"});
		for (int k = 0; k < p.lotes().size(); k++) {
			PlantaDaIndustria.LoteNoMundo lote = p.lotes().get(k);
			obras.add(new Object[] {lote.colocada(), InterioresDaIndustria.deQue(lote.tipo()), lote.estado(), k == turno,
					"o lote " + lote.tipo().name().toLowerCase(Locale.ROOT)});
		}
		for (Object[] o : obras) {
			PlantaDaIndustria.Colocada c = (PlantaDaIndustria.Colocada) o[0];
			InterioresDaIndustria.DeQue de = (InterioresDaIndustria.DeQue) o[1];
			double estado = (Double) o[2];
			boolean doTurno = (Boolean) o[3];
			String texto = o[4] + " (" + onde + ")";
			if (coisa.equals("turno")) {
				if (doTurno) {
					for (Interiores.Movel m : InterioresDaIndustria.noMundo(c, de, estado, true)) {
						if (m.mobilia() == Mobilia.ESTEIRA_DE_ROLETES || m.mobilia() == Mobilia.TORNO_MECANICO) {
							l.add(achado(m.x(), m.y(), m.z(), m.rumo(), "o turno interrompido: " + texto));
							break;
						}
					}
				}
				continue;
			}
			if (coisa.equals("relogio") || coisa.equals("relogio_arrancado") || coisa.equals("placa")) {
				for (Industria3I.NaParede w : Industria3I.daParedeNoMundo(c, de, estado)) {
					boolean serve = coisa.equals("placa") ? w.placa()
							: !w.placa() && w.mobilia() == Mobilia.RELOGIO_DE_PONTO && (coisa.equals("relogio") || w.variante() == 6 || w.variante() == 7);
					if (serve) {
						l.add(achado(w.x(), w.y() + 1, w.z(), w.rumo(), (w.placa() ? "a placa " + w.pictograma() : "o relógio " + w.variante()) + ": " + texto));
					}
				}
				continue;
			}
			List<Interiores.Movel> moveis = InterioresDaIndustria.noMundo(c, de, estado, doTurno);
			Interiores.Movel prensa = null;
			boolean posto = false;
			Interiores.Movel caido = null;
			Interiores.Movel domino = null;
			for (Interiores.Movel m : moveis) {
				int v = m.variante();
				Mobilia mob = m.mobilia();
				prensa = prensa == null && mob == Mobilia.PRENSA_EXCENTRICA ? m : prensa;
				posto |= mob == Mobilia.POSTO_DE_SOLDA;
				caido = caido == null && mob == Mobilia.PRATELEIRA_PORTA_PALLET && v >= 1 && v <= 5 ? m : caido;
				domino = domino == null && mob == Mobilia.PRATELEIRA_PORTA_PALLET && (v == 6 || v == 7) ? m : domino;
				boolean serve = switch (coisa) {
					case "prensa" -> mob == Mobilia.PRENSA_EXCENTRICA;
					case "prensa_sem_correia" -> mob == Mobilia.PRENSA_EXCENTRICA && v == 1;
					case "posto_de_solda" -> mob == Mobilia.POSTO_DE_SOLDA && v >= 6 && v <= 9;
					case "cortina_rasgada" -> mob == Mobilia.POSTO_DE_SOLDA && (v == 3 || v == 4);
					case "esteira" -> mob == Mobilia.ESTEIRA_DE_ROLETES && v >= 1 && v <= 3;
					case "esteira_faltando" -> mob == Mobilia.ESTEIRA_DE_ROLETES && v == 6;
					case "epis" -> mob == Mobilia.EPIS_LARGADOS;
					case "cartoes_no_chao" -> mob == Mobilia.RELOGIO_DE_PONTO && v >= 8;
					case "andar_caido" -> mob == Mobilia.PRATELEIRA_PORTA_PALLET && v >= 1 && v <= 5;
					case "domino" -> mob == Mobilia.PRATELEIRA_PORTA_PALLET && (v == 6 || v == 7);
					default -> false;
				};
				if (serve) {
					l.add(achado(m.x(), m.y(), m.z(), m.rumo(), mob.id() + " " + v + ": " + texto));
				}
			}
			if (coisa.equals("usinagem") && prensa != null && posto) {
				l.add(achado(prensa.x(), prensa.y(), prensa.z(), prensa.rumo(), "a usinagem com a prensa e o posto: " + texto));
			}
			if (coisa.equals("galpao_desabado") && caido != null && domino != null) {
				l.add(achado(domino.x(), domino.y(), domino.z(), domino.rumo(), "o galpão com o andar caído e o dominó: " + texto));
			}
		}
		return l;
	}

	// ============================================================================================ a rua
	/** Um item da rua com o de onde ele veio (o tipo do prédio e a cara; "rua" o do chunk). */
	record DaCidade(Rua3I.Item item, String de) {
	}

	private static final Map<Long, List<DaCidade>> GUARDADAS = new LinkedHashMap<>(16, 0.75F, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<Long, List<DaCidade>> mais) {
			return this.size() > CIDADES;
		}
	};

	/** Os itens da rua da 3I de uma cidade (os dos prédios e os do chunk), feitos uma vez e guardados. */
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
			Ambiente cara = Rua3I.cara(p);
			String de = p.tipo().name().toLowerCase(Locale.ROOT) + (cara == Ambiente.BAR ? " bar" : cara == Ambiente.LANCHONETE ? " lanchonete" : "");
			for (Rua3I.Item i : Rua3I.doPredio(r, planta, p)) {
				l.add(new DaCidade(i, de));
			}
		}
		int raio = c.raio() + 16;
		for (int x0 = Math.floorDiv(c.x() - raio, 16) * 16; x0 <= c.x() + raio; x0 += 16) {
			for (int z0 = Math.floorDiv(c.z() - raio, 16) * 16; z0 <= c.z() + raio; z0 += 16) {
				for (Rua3I.Item i : Rua3I.daRua(r, x0, z0)) {
					l.add(new DaCidade(i, "rua"));
				}
				// o lixo da cota (LixoNasRuas): o saco que o mundo troca pelo rasgado (Rua3I.rasgado, a conta do construir) e os objetos
				// perdidos da calçada (o passo 5 do plano da rua); só no topo inteiro, onde o mundo os põe
				List<Trecho> trechos = r.trechosPerto(x0, z0, x0 + 15, z0 + 15);
				List<LixoNasRuas.Lixo> montes = new ArrayList<>(LixoNasRuas.doChunk(trechos, x0, z0));
				montes.addAll(LixoNasRuas.focosDoChunk(r, trechos, x0, z0));
				for (LixoNasRuas.Lixo m : montes) {
					int rasgado = Rua3I.rasgado(m);
					boolean perdido = m.mobilia() == Mobilia.GUARDA_CHUVA || m.mobilia() == Mobilia.OBJETO_PERDIDO;
					if (rasgado < 0 && !perdido) {
						continue;
					}
					double topo = LixoNasRuas.topoDaColuna(r, m);
					if (Math.abs(topo - Math.rint(topo)) > 1e-6) {
						continue;
					}
					Mobilia qual = rasgado >= 0 ? Mobilia.SACO_DE_LIXO_RASGADO : m.mobilia();
					int v = rasgado >= 0 ? rasgado : LixoNasRuas.variante(m.mobilia(), m.x(), m.z());
					l.add(new DaCidade(new Rua3I.Item(m.x(), (int) Math.rint(topo), m.z(), qual, m.rumo(), Mobilia.Estado.GASTO, v, Rua3I.Apoio.CHAO),
							"lixo"));
				}
			}
		}
		List<DaCidade> pronta = List.copyOf(l);
		synchronized (GUARDADAS) {
			GUARDADAS.put(c.semente(), pronta);
		}
		return pronta;
	}

	/** O item da rua serve à coisa pedida? */
	static boolean serve(DaCidade d, String coisa) {
		Rua3I.Item i = d.item();
		Mobilia m = i.mobilia();
		int v = i.variante();
		boolean rua = d.de().equals("rua");
		Rua3I.Apoio a = i.apoio();
		return switch (coisa) {
			case "mesas" -> m == Mobilia.MESA_DE_BAR && !rua;
			case "guarda_sol" -> m == Mobilia.GUARDA_SOL && v <= 3;
			case "guarda_sol_caido" -> m == Mobilia.GUARDA_SOL && (v == 8 || v == 9);
			case "guarda_sol_na_mesa" -> m == Mobilia.GUARDA_SOL && v >= 10;
			case "casco" -> m == Mobilia.CASCO_DE_GARRAFA && d.de().endsWith("bar");
			case "copo_lanchonete" -> m == Mobilia.COPO_DESCARTAVEL && d.de().endsWith("lanchonete");
			case "embalagem" -> m == Mobilia.EMBALAGEM_DE_COMIDA && !rua;
			case "bota_fora" -> !rua && (d.de().startsWith("casa") || d.de().startsWith("sobrado")) && a == Rua3I.Apoio.CHAO
					&& (m == Mobilia.SOFA || m == Mobilia.PRIVADA || m == Mobilia.TV_DE_TUBO || m == Mobilia.TAPETE_SUJO || m == Mobilia.ENTULHO_SOLTO);
			case "colchao_em_pe" -> m == Mobilia.COLCHAO_NO_CHAO && v == 2;
			case "sacola_grade" -> m == Mobilia.SACOLA_ENGANCHADA && a == Rua3I.Apoio.PAINEL && v <= 5;
			case "sacola_cheia" -> m == Mobilia.SACOLA_ENGANCHADA && v == 9;
			case "sacola_tronco" -> m == Mobilia.SACOLA_ENGANCHADA && a == Rua3I.Apoio.TRONCO;
			case "sacola_muro" -> m == Mobilia.SACOLA_ENGANCHADA && a == Rua3I.Apoio.PAREDE;
			case "acumulado_fachada" -> m == Mobilia.LIXO_ACUMULADO && !rua && (a == Rua3I.Apoio.PAREDE || a == Rua3I.Apoio.CANTO);
			case "acumulado_grade" -> m == Mobilia.LIXO_ACUMULADO && !rua && a == Rua3I.Apoio.PAINEL;
			case "acumulado_abrigo" -> m == Mobilia.LIXO_ACUMULADO && rua;
			case "folha_grade" -> m == Mobilia.FOLHA_PRESA && !rua && a == Rua3I.Apoio.PAINEL;
			case "folha_vidro" -> m == Mobilia.FOLHA_PRESA && rua && a == Rua3I.Apoio.PAINEL;
			case "folha_poste" -> m == Mobilia.FOLHA_PRESA && a == Rua3I.Apoio.POSTE;
			case "copo_ponto" -> m == Mobilia.COPO_DESCARTAVEL && rua;
			case "banca" -> rua && (m == Mobilia.REVISTAS || m == Mobilia.PILHA_DE_JORNAIS || m == Mobilia.JORNAL_ENROLADO);
			case "barricada_moveis" -> rua && (m == Mobilia.SOFA || m == Mobilia.GELADEIRA || m == Mobilia.GUARDA_ROUPA || m == Mobilia.COLCHAO_NO_CHAO);
			case "saco_rasgado" -> m == Mobilia.SACO_DE_LIXO_RASGADO && d.de().equals("lixo");
			case "guarda_chuva_calcada" -> m == Mobilia.GUARDA_CHUVA && d.de().equals("lixo");
			case "calcado_calcada" -> m == Mobilia.OBJETO_PERDIDO && d.de().equals("lixo");
			default -> false;
		};
	}

	// ============================================================================================ o metrô
	static List<IrNaCampanha.Achado> noMetro(PlantaDoMetro metro, String coisa) {
		List<IrNaCampanha.Achado> l = new ArrayList<>();
		switch (coisa) {
			case "abrigo_metro" -> {
				for (Metro3I.Peca p : Metro3I.abrigo(metro)) {
					if (p.mobilia() == Mobilia.COLCHAO_NO_CHAO) {
						l.add(achado(p.x(), p.y(), p.z(), p.rumo(), "o abrigo no metrô (" + Metro3I.abrigo(metro).size() + " peças)"));
						break;
					}
				}
			}
			case "acumulado_escada" -> {
				for (PlantaDoMetro.Acesso a : metro.acessos()) {
					for (Metro3I.Peca p : Metro3I.peDaEscada(metro, a.x0() - 4, a.z0() - 4, a.x1() + 4, a.z1() + 4)) {
						l.add(achado(p.x(), p.y(), p.z(), p.rumo(), "o lixo acumulado no pé da escada"));
					}
				}
			}
			default -> {
				for (PlantaDoMetro.Estacao e : metro.estacoes()) {
					PlantaDoMetro.Linha li = metro.linhas().get(e.linha());
					int cx = li.x(e.s(), 0);
					int cz = li.z(e.s(), 0);
					for (Metro3I.Peca p : Metro3I.doMetro(metro, cx - 30, cz - 30, cx + 30, cz + 30)) {
						boolean serve = coisa.equals("copo_metro") ? p.mobilia() == Mobilia.COPO_DESCARTAVEL
								: p.mobilia() == Mobilia.GUARDA_CHUVA || p.mobilia() == Mobilia.OBJETO_PERDIDO;
						if (serve) {
							l.add(achado(p.x(), p.y(), p.z(), p.rumo(), p.mobilia().id() + " no metrô"));
							break;
						}
					}
				}
			}
		}
		return l;
	}

	// ============================================================================================ a busca
	/** As coisas a até 'raio' de (px, pz), da mais perto para a mais longe (as cidades, os distritos e os presídios mais perto primeiro, até bastar). */
	static List<IrNaCampanha.Achado> achar(Rodovias r, String coisa, int px, int pz, int raio, int bastam) {
		List<IrNaCampanha.Achado> saida = new ArrayList<>();
		if (DA_INDUSTRIA.contains(coisa)) {
			List<PlantaDaIndustria> distritos = new ArrayList<>(IndustriasDoMundo.de(r, r.vulcoes()).perto(px - raio, pz - raio, px + raio, pz + raio, 0));
			distritos.sort((a, b) -> Double.compare(Math.hypot(a.entrada().x0() - px, a.entrada().z0() - pz), Math.hypot(b.entrada().x0() - px,
					b.entrada().z0() - pz)));
			for (PlantaDaIndustria p : distritos) {
				if (bastou(saida, bastam, Math.hypot(p.entrada().x0() - px, p.entrada().z0() - pz) - 400)) {
					break;
				}
				saida.addAll(medir(noDistrito(p, coisa), px, pz, raio));
				ordenar(saida);
			}
		} else if (DO_PRESIDIO.contains(coisa)) {
			for (PlantaDoPresidio pl : r.presidios().perto(px - raio, pz - raio, px + raio, pz + raio, 0)) {
				for (Predio p : pl.predios()) {
					for (Rua3I.Item i : Rua3I.doPredio(r, pl, p)) {
						if (i.apoio() == Rua3I.Apoio.CONCERTINA) {
							saida.add(achado(i.x(), i.y(), i.z(), i.rumo(), "a sacola na concertina do presídio"));
						}
					}
				}
			}
			saida = medir(saida, px, pz, raio);
			ordenar(saida);
		} else {
			List<Povoado> cidades = new ArrayList<>();
			for (Povoado no : r.povoados().nosPerto(px, pz, raio / Povoados.CELULA_VILA + 1)) {
				boolean serve = DO_METRO.contains(coisa) ? no.tipo() == Povoados.Tipo.METROPOLE
						: no.tipo() == Povoados.Tipo.METROPOLE || no.tipo() == Povoados.Tipo.VILA;
				if (serve && no.distancia(px, pz) <= raio + no.raio()) {
					cidades.add(no);
				}
			}
			cidades.sort((a, b) -> Double.compare(a.distancia(px, pz), b.distancia(px, pz)));
			for (Povoado c : cidades) {
				if (bastou(saida, bastam, c.distancia(px, pz) - c.raio())) {
					break;
				}
				List<IrNaCampanha.Achado> l = new ArrayList<>();
				if (DO_METRO.contains(coisa)) {
					PlantaDaMetropole planta = r.plantaDaMetropole(c);
					if (planta.metro() != null) {
						l.addAll(noMetro(planta.metro(), coisa));
					}
				} else {
					String nome = (c.tipo() == Povoados.Tipo.METROPOLE ? "a metrópole " : "a vila ") + c.x() + ", " + c.z();
					for (DaCidade d : daCidade(r, c)) {
						if (serve(d, coisa)) {
							Rua3I.Item i = d.item();
							l.add(achado(i.x(), i.y(), i.z(), i.rumo(), i.mobilia().id() + " " + i.variante() + " (" + d.de() + ", " + nome + ")"));
						}
					}
				}
				saida.addAll(medir(l, px, pz, raio));
				ordenar(saida);
			}
		}
		return saida;
	}

	private static boolean bastou(List<IrNaCampanha.Achado> saida, int bastam, double maisPerto) {
		return saida.size() >= bastam && maisPerto > saida.get(bastam - 1).distancia();
	}

	private static List<IrNaCampanha.Achado> medir(List<IrNaCampanha.Achado> l, int px, int pz, int raio) {
		List<IrNaCampanha.Achado> saida = new ArrayList<>();
		for (IrNaCampanha.Achado a : l) {
			double d = Math.hypot(a.ponto()[0] - px, a.ponto()[2] - pz);
			if (d <= raio) {
				saida.add(new IrNaCampanha.Achado(a.ponto(), a.rumo(), a.texto(), d));
			}
		}
		return saida;
	}

	private static void ordenar(List<IrNaCampanha.Achado> l) {
		l.sort((a, b) -> Double.compare(a.distancia(), b.distancia()));
	}

	/** A busca que alarga até achar o INDICE-ésimo (o que o comando e o teste usam). */
	static List<IrNaCampanha.Achado> nasBuscas(Rodovias r, String coisa, int px, int pz, int indice) {
		List<IrNaCampanha.Achado> achados = List.of();
		int[] alcances = DA_INDUSTRIA.contains(coisa) || DO_PRESIDIO.contains(coisa) ? ALCANCES_LONGE : rara(coisa) ? ALCANCES_RAROS : ALCANCES;
		for (int raio : alcances) {
			achados = achar(r, coisa, px, pz, raio, indice + 1);
			if (achados.size() > indice) {
				return achados;
			}
		}
		return achados;
	}

	/** O último alcance da busca da coisa (o teste confere a distância por ele). */
	static int alcance(String coisa) {
		int[] a = DA_INDUSTRIA.contains(coisa) || DO_PRESIDIO.contains(coisa) ? ALCANCES_LONGE : rara(coisa) ? ALCANCES_RAROS : ALCANCES;
		return a[a.length - 1];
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
			String falha = "[dd] decoracao3i: só há " + achados.size() + " (" + coisa + ")";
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
		// a câmera não atravessa a parede nem o pilar (a 1ª rodada saiu atrás do pilar da usinagem e dentro do teto da entrada): anda do alvo
		// para o lado da vista, subindo junto, e para antes do primeiro bloco que não é ar na altura do corpo ou do olho; no mínimo a 1,2
		double t = vista.equals("cima") ? altura : distancia;
		for (double q = 0.6; q <= t + 1e-9; q += 0.2) {
			double x = a.ponto()[0] + para[0] * (vista.equals("cima") ? 0 : q);
			double z = a.ponto()[2] + para[1] * (vista.equals("cima") ? 0 : q);
			double y = vista.equals("cima") ? alvoY + q : alvoY + altura * q / Math.max(1e-9, t);
			if (q >= 1.2 && (cheio(level, x, y, z) || cheio(level, x, y + 1.0, z) || cheio(level, x, y + 1.62, z))) {
				t = q - 0.2;
				break;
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
		String texto = String.format(Locale.ROOT, "[dd] decoracao3i (%s) %d: %s; em (%.1f, %.1f, %.1f), %.0f blocos da origem", coisa, indice, a.texto(), a.ponto()[0],
				a.ponto()[1], a.ponto()[2], a.distancia());
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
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
		for (String coisa : todas()) {
			List<IrNaCampanha.Achado> l = achar(r, coisa, o[0], o[1], raio, Integer.MAX_VALUE);
			n.put(coisa, l.size());
			if (!l.isEmpty()) {
				IrNaCampanha.Achado a = l.get(0);
				maisPerto.put(coisa, String.format(Locale.ROOT, "(%.0f, %.0f, %.0f) a %.0f", a.ponto()[0], a.ponto()[1], a.ponto()[2], a.distancia()));
			}
		}
		String texto = String.format(Locale.ROOT, "[dd] decoracao3i a até %d de (%d, %d): %s; as mais perto %s", raio, o[0], o[1], n, maisPerto);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
