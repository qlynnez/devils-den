package com.devilsden.dev;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import com.devilsden.carros.Trens;
import com.devilsden.decoracao.Ambiente;
import com.devilsden.decoracao.Comodos;
import com.devilsden.decoracao.Guardados;
import com.devilsden.decoracao.Industria3I;
import com.devilsden.decoracao.Interiores;
import com.devilsden.decoracao.Interiores3D;
import com.devilsden.decoracao.InterioresDaBase;
import com.devilsden.decoracao.InterioresDaIndustria;
import com.devilsden.decoracao.Mobiliar;
import com.devilsden.decoracao.Mobilia;
import com.devilsden.decoracao.Rua3I;
import com.devilsden.decoracao.Rua4A;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto;
import com.devilsden.ruinas.cidade.PlantaDoMetro;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.industria.IndustriasDoMundo;
import com.devilsden.ruinas.industria.PlantaDaIndustria;
import com.devilsden.ruinas.militar.BasesDoMundo;
import com.devilsden.ruinas.militar.PlantaDaBase;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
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
 * A câmera e a contagem da FRENTE 4A DA DECORAÇÃO PARTE 3 (a onda 4, 10/11/2026; o aeroporto por dentro, a base, a indústria por dentro e a
 * lixeira seletiva; proposta do agente):
 * <pre>
 * /dd decoracao4a origem X Z                       a origem fixa das buscas (sem ela, onde o jogador está)
 * /dd decoracao4a ir COISA INDICE VISTA DIST ALT   a câmera a DIST da INDICE-ésima COISA mais perto da origem, ALT acima dela
 * /dd decoracao4a contar RAIO                      quantas de cada coisa a até RAIO (no log e no chat)
 * /dd decoracao4a vitrine | vitrine ver N K        o tablado com uma fileira por bloco novo (VitrineDa4A); a câmera na janela K da fileira N
 * </pre>
 * As COISAS são as linhas da 4A e as variantes que as definem, por lugar: o AEROPORTO (o terminal: a imigração, o free shop, a revistaria, a
 * passarela, a máquina de embalar, o guarda-volumes, o medidor, a caixa despachada, a mochila; o hangar: o macaco e a plataforma; a torre: o
 * console), o PRESÍDIO (o caldeirão), a BASE (o caldeirão, a plataforma, o console, a central militar, o armário do soldado, o baú de madeira
 * crua, o macaco), a INDÚSTRIA (o reator, a ensacadeira, o pé dos silos, o banco de baterias, o vestiário, o laboratório, o caldeirão, o
 * extintor e o relógio, o carrinho de mão) e a CIDADE (a lixeira seletiva na praça, no pátio da escola, no shopping, na calçada do mercado,
 * no metrô e no abrigo da avenida; a mochila na escola e no quarto). As buscas alargam a 4.000, 16.000 e 32.000 (o aeroporto, o presídio, a
 * base e a indústria) e a 2.000, 6.000 e 16.000 (a cidade e o metrô); o lugar mais perto primeiro, até bastar.
 */
final class IrNa4A {
	static final List<String> DO_AEROPORTO = List.of("imigracao", "cabine_estilhacada", "free_shop", "torre_saqueada", "revistaria",
			"expositor_revirado", "passarela", "passarela_sem_vidro", "maquina_de_embalar", "mala_embrulhada", "guarda_volumes",
			"guarda_volumes_arrombado", "guarda_volumes_do_loot", "medidor", "mala_entalada", "caixa_despachada", "caixa_no_filme", "mochila_terminal",
			"macaco", "macaco_asa", "plataforma_hangar", "plataforma_tombada", "console_torre", "tela_arrancada");
	static final List<String> DO_PRESIDIO = List.of("caldeirao_presidio");
	static final List<String> DA_BASE = List.of("caldeirao_base", "caldeirao_basculado", "plataforma_base", "console_base", "central_militar",
			"armario_do_soldado", "armario_arrombado", "bau_madeira_crua", "macaco_base", "rancho", "alojamento", "torre_da_base");
	static final List<String> DA_INDUSTRIA = List.of("reator", "reator_sem_motor", "ensacadeira", "saco_caido", "silos", "baterias",
			"baterias_saqueado", "vestiario", "armarios_abertos", "laboratorio", "caldeirao_industria", "extintor_industria", "carrinho_galpao");
	static final List<String> DA_CIDADE = List.of("seletiva_praca", "seletiva_escola", "seletiva_shopping", "inox_shopping", "seletiva_tombada",
			"seletiva_mercado", "mochila_escola", "mochila_quarto", "mochila_aberta");
	static final List<String> DO_METRO = List.of("lixeira_metro", "inox_metro");
	static final List<String> DA_RUA = List.of("lixeira_abrigo");
	static final int[] ALCANCES_LONGE = {4000, 16000, 32000};
	/** A base (a 4C: as bases são poucas; a rodada 1 da 4A não achou o console nem a central a até 32.000): mais a de 48.000. */
	static final int[] ALCANCES_DA_BASE = {4000, 16000, 32000, 48000};

	/** As coisas que a busca leva até 48.000: as da base e o macaco debaixo da asa (o hangar com o avião é raro). */
	static boolean ateLonge(String coisa) {
		return DA_BASE.contains(coisa) || coisa.equals("macaco_asa");
	}
	static final int[] ALCANCES = {2000, 6000, 16000};
	private static final List<String> VISTAS = List.of("lado", "outro_lado", "frente", "tras", "diagonal", "diagonal_tras", "cima");
	private static final int GUARDADOS = 12;
	/** A origem fixa das buscas (a lição da 2A: a busca não anda com a câmera); null, a posição de quem chama. */
	static volatile int[] origem;

	private IrNa4A() {
	}

	static List<String> todas() {
		List<String> l = new ArrayList<>(DO_AEROPORTO);
		l.addAll(DO_PRESIDIO);
		l.addAll(DA_BASE);
		l.addAll(DA_INDUSTRIA);
		l.addAll(DA_CIDADE);
		l.addAll(DO_METRO);
		l.addAll(DA_RUA);
		return l;
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		var ir = Commands.literal("ir");
		for (String coisa : todas()) {
			ir.then(Commands.literal(coisa).then(Commands.argument("indice", IntegerArgumentType.integer(0, 500)).then(Commands.argument("vista",
					StringArgumentType.word()).then(Commands.argument("distancia", IntegerArgumentType.integer(0, 600)).then(Commands.argument("altura",
							IntegerArgumentType.integer(-20, 400)).executes(c -> ir(c, coisa)))))));
		}
		dispatcher.register(Commands.literal("dd").then(Commands.literal("decoracao4a").then(ir)
				.then(Commands.literal("contar").then(Commands.argument("raio", IntegerArgumentType.integer(64, 32000)).executes(IrNa4A::contar)))
				.then(Commands.literal("origem").then(Commands.argument("x", IntegerArgumentType.integer()).then(Commands.argument("z",
						IntegerArgumentType.integer()).executes(c -> {
							origem = new int[] {IntegerArgumentType.getInteger(c, "x"), IntegerArgumentType.getInteger(c, "z")};
							c.getSource().sendSuccess(() -> Component.literal("[dd] decoracao4a: a origem em " + origem[0] + ", " + origem[1]), false);
							return 1;
						})))).then(Commands.literal("vitrine").executes(VitrineDa4A::vitrine).then(Commands.literal("ver").then(Commands.argument("n",
								IntegerArgumentType.integer(0, 40)).then(Commands.argument("k", IntegerArgumentType.integer(0, 12)).executes(VitrineDa4A::ver)))))));
	}

	private static IrNaCampanha.Achado achado(double x, double y, double z, int rumo, String texto) {
		return new IrNaCampanha.Achado(new double[] {x + 0.5, y, z + 0.5}, IrNaRua3R.yawDoRumo(rumo), texto, 0);
	}

	/** A coisa que o móvel mostra (no ambiente dele), ou null. */
	static String coisa(Interiores.Movel m, Ambiente am, String coisa) {
		Mobilia mo = m.mobilia();
		int v = m.variante();
		boolean serve = switch (coisa) {
			case "imigracao" -> mo == Mobilia.CABINE_DE_IMIGRACAO;
			case "cabine_estilhacada" -> mo == Mobilia.CABINE_DE_IMIGRACAO && (v == 1 || v == 4);
			case "free_shop" -> mo == Mobilia.TORRE_DE_PERFUMES;
			case "torre_saqueada" -> mo == Mobilia.TORRE_DE_PERFUMES && (v == 1 || v == 4);
			case "revistaria" -> mo == Mobilia.EXPOSITOR_DE_REVISTAS;
			case "expositor_revirado" -> mo == Mobilia.EXPOSITOR_DE_REVISTAS && (v == 1 || v == 4);
			case "passarela" -> mo == Mobilia.ESTEIRA_ROLANTE_PLANA;
			case "passarela_sem_vidro" -> mo == Mobilia.ESTEIRA_ROLANTE_PLANA && v == 2;
			case "maquina_de_embalar" -> mo == Mobilia.MAQUINA_DE_EMBALAR_MALAS;
			case "mala_embrulhada" -> mo == Mobilia.MAQUINA_DE_EMBALAR_MALAS && v == 3;
			case "guarda_volumes" -> mo == Mobilia.GUARDA_VOLUMES;
			case "guarda_volumes_arrombado" -> mo == Mobilia.GUARDA_VOLUMES && v >= 6;
			case "medidor" -> mo == Mobilia.MEDIDOR_DE_BAGAGEM;
			case "mala_entalada" -> mo == Mobilia.MEDIDOR_DE_BAGAGEM && v % 3 == 1;
			case "caixa_despachada" -> mo == Mobilia.CAIXA_DE_PAPELAO && v > 0;
			case "caixa_no_filme" -> mo == Mobilia.CAIXA_DE_PAPELAO && v == 4;
			case "mochila_terminal" -> mo == Mobilia.MOCHILA && (am == Ambiente.SAGUAO || am == Ambiente.ESPERA || am == Ambiente.RESTITUICAO
					|| am == Ambiente.IMIGRACAO);
			case "macaco" -> mo == Mobilia.MACACO_DE_AVIAO && am == Ambiente.HANGAR;
			case "macaco_asa" -> mo == Mobilia.MACACO_DE_AVIAO && v == 5;
			case "plataforma_hangar" -> mo == Mobilia.PLATAFORMA_DE_MANUTENCAO && am == Ambiente.HANGAR;
			case "plataforma_tombada" -> mo == Mobilia.PLATAFORMA_DE_MANUTENCAO && v == 4;
			case "console_torre" -> mo == Mobilia.CONSOLE_DE_RADAR && am == Ambiente.ESCRITORIO_DA_INDUSTRIA;
			case "tela_arrancada" -> mo == Mobilia.CONSOLE_DE_RADAR && v == 2;
			case "caldeirao_presidio", "caldeirao_base", "caldeirao_industria" -> mo == Mobilia.CALDEIRAO_BASCULANTE;
			case "caldeirao_basculado" -> mo == Mobilia.CALDEIRAO_BASCULANTE && (v == 1 || v == 4);
			case "plataforma_base" -> mo == Mobilia.PLATAFORMA_DE_MANUTENCAO;
			case "console_base" -> mo == Mobilia.CONSOLE_DE_RADAR;
			case "central_militar" -> mo == Mobilia.CENTRAL_DE_RADIO && v >= 3;
			case "armario_do_soldado" -> mo == Mobilia.ARMARIO_DE_ACO && v >= 1;
			case "armario_arrombado" -> mo == Mobilia.ARMARIO_DE_ACO && v == 3;
			case "bau_madeira_crua" -> mo == Mobilia.BAU_DE_PE_DE_CAMA && v == 1;
			case "macaco_base" -> mo == Mobilia.MACACO_DE_AVIAO;
			case "rancho" -> mo == Mobilia.CALDEIRAO_BASCULANTE || am == Ambiente.REFEITORIO && mo == Mobilia.FOGAO_INDUSTRIAL;
			case "alojamento" -> am == Ambiente.ALOJAMENTO && (mo == Mobilia.ARMARIO_DE_ACO || mo == Mobilia.BAU_DE_PE_DE_CAMA);
			case "torre_da_base" -> am == Ambiente.TORRE_DA_BASE && mo == Mobilia.CONSOLE_DE_RADAR;
			case "reator" -> mo == Mobilia.REATOR_DE_AGITACAO;
			case "reator_sem_motor" -> mo == Mobilia.REATOR_DE_AGITACAO && v == 3;
			case "ensacadeira" -> mo == Mobilia.ENSACADEIRA;
			case "saco_caido" -> mo == Mobilia.ENSACADEIRA && v == 3;
			case "baterias" -> mo == Mobilia.BANCO_DE_BATERIAS;
			case "baterias_saqueado" -> mo == Mobilia.BANCO_DE_BATERIAS && v >= 2 && v <= 4;
			case "vestiario" -> mo == Mobilia.BANCO_DE_VESTIARIO;
			case "armarios_abertos" -> mo == Mobilia.ARMARIO_DE_BOMBEIRO && v >= 3;
			case "laboratorio" -> mo == Mobilia.BANCADA_DE_LABORATORIO;
			case "carrinho_galpao" -> mo == Mobilia.CARRINHO_DE_MAO;
			case "seletiva_praca" -> mo == Mobilia.LIXEIRA_DE_COLETA_SELETIVA && am == Ambiente.PRACA;
			case "seletiva_escola" -> mo == Mobilia.LIXEIRA_DE_COLETA_SELETIVA && am == Ambiente.PATIO_DA_ESCOLA;
			case "seletiva_shopping" -> mo == Mobilia.LIXEIRA_DE_COLETA_SELETIVA && am == Ambiente.SHOPPING;
			case "inox_shopping" -> mo == Mobilia.LIXEIRA_DE_COLETA_SELETIVA && am == Ambiente.SHOPPING && v >= 7;
			case "seletiva_tombada" -> mo == Mobilia.LIXEIRA_DE_COLETA_SELETIVA && v <= 2 && m.estado() == Mobilia.Estado.TOMBADO;
			case "mochila_escola" -> mo == Mobilia.MOCHILA && am == Ambiente.ESCOLA;
			case "mochila_quarto" -> mo == Mobilia.MOCHILA && (am == Ambiente.QUARTO || am == Ambiente.QUARTO_DE_CRIANCA);
			case "mochila_aberta" -> mo == Mobilia.MOCHILA && (v == 6 || v == 7);
			default -> false;
		};
		return serve ? coisa : null;
	}

	/** O ambiente de cada móvel do prédio (pelo cômodo dele no Interiores.comodos). */
	private static Ambiente ambiente(Predio p, List<Comodos.Comodo> comodos, Interiores.Mobiliado mob, Interiores.Movel m) {
		for (int k = 0; k < comodos.size() && k < mob.ambientes().size(); k++) {
			Comodos.Comodo c = comodos.get(k);
			int dy = m.y() - p.piso() - c.y;
			if (dy >= 0 && dy <= 2 && c.contem(m.x() - p.x0(), m.z() - p.z0())) {
				return mob.ambientes().get(k);
			}
		}
		return Ambiente.NENHUM;
	}

	/** As coisas de um prédio (o Mobiliado guardado do Mobiliar; no terminal, também os guarda-volumes do loot). */
	static List<IrNaCampanha.Achado> noPredio(Rodovias r, Planta planta, Predio p, String coisa, String onde) {
		List<IrNaCampanha.Achado> l = new ArrayList<>();
		if (coisa.equals("guarda_volumes_do_loot")) {
			for (Guardados.Guardado g : Mobiliar.guardadosDoPredio(r, planta, p)) {
				if (g.mobilia() == Mobilia.GUARDA_VOLUMES) {
					l.add(achado(g.x(), g.y(), g.z(), g.rumo(), "o guarda-volumes do loot " + g.variante() + " (" + onde + ")"));
				}
			}
			return l;
		}
		if (coisa.equals("macaco_asa")) {
			// o erguido debaixo da asa é a conta do MUNDO (o plano dos aviões: Aeroporto4A.debaixoDasAsas), não a do prédio
			if (planta instanceof PlantaDoAeroporto pa) {
				for (Interiores.Movel m : com.devilsden.decoracao.Aeroporto4A.debaixoDasAsas(r, pa, p)) {
					l.add(achado(m.x(), m.y(), m.z(), m.rumo(), "o macaco debaixo da asa (" + onde + ")"));
				}
			}
			return l;
		}
		Interiores.Mobiliado mob = Mobiliar.mobiliadoDoPredio(r, planta, p);
		Volume v = r.volume(p, planta.explosoes());
		List<Comodos.Comodo> comodos = Interiores.comodos(p, v);
		for (Interiores.Movel m : mob.moveis()) {
			Ambiente am = ambiente(p, comodos, mob, m);
			if (coisa(m, am, coisa) != null) {
				l.add(achado(m.x(), m.y(), m.z(), m.rumo(), m.mobilia().id() + " " + m.variante() + " (" + am.name().toLowerCase(Locale.ROOT) + ", " + onde + ")"));
			}
		}
		if (coisa.equals("seletiva_mercado")) {
			for (Interiores.Movel m : Rua4A.daCalcada(r, planta, p, Interiores3D.daCalcada(r, planta, p, mob))) {
				l.add(achado(m.x(), m.y(), m.z(), m.rumo(), "a lixeira " + m.variante() + " na calçada do mercado (" + onde + ")"));
			}
		}
		return l;
	}

	/** As coisas de uma obra da indústria colocada (os do chão e os de parede). */
	static List<IrNaCampanha.Achado> naObra(PlantaDaIndustria.Colocada c, InterioresDaIndustria.DeQue de, double estado, String coisa, String onde) {
		List<IrNaCampanha.Achado> l = new ArrayList<>();
		if (coisa.equals("extintor_industria")) {
			for (Industria3I.NaParede w : Industria3I.daParedeNoMundo(c, de, estado)) {
				if (w.mobilia() == Mobilia.EXTINTOR || w.mobilia() == Mobilia.RELOGIO_DE_PAREDE) {
					l.add(achado(w.x(), w.y() + 1, w.z(), w.rumo(), w.mobilia().id() + " na parede (" + onde + ")"));
				}
			}
			return l;
		}
		for (Interiores.Movel m : InterioresDaIndustria.noMundo(c, de, estado)) {
			boolean serve = coisa.equals("silos") ? m.mobilia() == Mobilia.MIUDOS_DOS_SILOS && m.y() == c.y0() + 1 && de == InterioresDaIndustria.DeQue.SILOS
					: coisa.equals("caldeirao_industria") ? m.mobilia() == Mobilia.CALDEIRAO_BASCULANTE : coisa(m, Ambiente.NENHUM, coisa) != null;
			if (serve) {
				l.add(achado(m.x(), m.y(), m.z(), m.rumo(), m.mobilia().id() + " " + m.variante() + " (" + onde + ")"));
			}
		}
		return l;
	}

	// ============================================================================================ a busca

	/** As coisas a até 'raio' de (px, pz), da mais perto para a mais longe (o lugar mais perto primeiro, até bastar). */
	static List<IrNaCampanha.Achado> achar(Rodovias r, String coisa, int px, int pz, int raio, int bastam) {
		List<IrNaCampanha.Achado> saida = new ArrayList<>();
		if (DO_AEROPORTO.contains(coisa)) {
			Predio.Tipo tipo = coisa.startsWith("macaco") || coisa.startsWith("plataforma") ? Predio.Tipo.HANGAR
					: coisa.equals("console_torre") || coisa.equals("tela_arrancada") ? Predio.Tipo.TORRE_DE_CONTROLE : Predio.Tipo.TERMINAL;
			List<PlantaDoAeroporto> aeroportos = new ArrayList<>(r.aeroportos().perto(px - raio, pz - raio, px + raio, pz + raio, 0));
			aeroportos.sort((a, b) -> Double.compare(distancia(a.predios(), px, pz), distancia(b.predios(), px, pz)));
			for (PlantaDoAeroporto pa : aeroportos) {
				if (bastou(saida, bastam, distancia(pa.predios(), px, pz) - 400)) {
					break;
				}
				for (Predio p : pa.predios()) {
					if (p.tipo() == tipo) {
						saida.addAll(medir(noPredio(r, pa, p, coisa, "o aeroporto"), px, pz, raio));
					}
				}
				ordenar(saida);
			}
		} else if (DO_PRESIDIO.contains(coisa)) {
			for (PlantaDoPresidio pl : r.presidios().perto(px - raio, pz - raio, px + raio, pz + raio, 0)) {
				for (Predio p : pl.predios()) {
					if (p.tipo() == Predio.Tipo.PRESIDIO) {
						saida.addAll(medir(noPredio(r, pl, p, coisa, "o presídio"), px, pz, raio));
					}
				}
			}
			ordenar(saida);
		} else if (DA_BASE.contains(coisa)) {
			List<PlantaDaBase> bases = new ArrayList<>(BasesDoMundo.de(r).perto(px - raio, pz - raio, px + raio, pz + raio, 0));
			for (PlantaDaBase b : bases) {
				InterioresDaBase.Mobiliada mob = InterioresDaBase.daBase(b);
				for (int i = 0; i < mob.moveis().size(); i++) {
					Interiores.Movel m = mob.moveis().get(i);
					Ambiente am = i < mob.ambientes().size() ? mob.ambientes().get(i) : Ambiente.NENHUM;
					if (coisa(m, am, coisa) != null) {
						saida.add(achado(m.x(), m.y(), m.z(), m.rumo(), m.mobilia().id() + " " + m.variante() + " (" + am.name().toLowerCase(Locale.ROOT)
								+ ", a base)"));
					}
				}
			}
			saida = medir(saida, px, pz, raio);
			ordenar(saida);
		} else if (DA_INDUSTRIA.contains(coisa)) {
			List<PlantaDaIndustria> distritos = new ArrayList<>(IndustriasDoMundo.de(r, r.vulcoes()).perto(px - raio, pz - raio, px + raio, pz + raio, 0));
			distritos.sort((a, b) -> Double.compare(Math.hypot(a.entrada().x0() - px, a.entrada().z0() - pz), Math.hypot(b.entrada().x0() - px,
					b.entrada().z0() - pz)));
			for (PlantaDaIndustria p : distritos) {
				if (bastou(saida, bastam, Math.hypot(p.entrada().x0() - px, p.entrada().z0() - pz) - 400)) {
					break;
				}
				String onde = "o distrito da metrópole " + p.sitio().cidade().x() + ", " + p.sitio().cidade().z();
				saida.addAll(medir(naObra(p.entrada(), InterioresDaIndustria.DeQue.ENTRADA, 0.6, coisa, "a entrada, " + onde), px, pz, raio));
				for (PlantaDaIndustria.LoteNoMundo lote : p.lotes()) {
					saida.addAll(medir(naObra(lote.colocada(), InterioresDaIndustria.deQue(lote.tipo()), lote.estado(), coisa,
							"o lote " + lote.tipo().name().toLowerCase(Locale.ROOT) + ", " + onde), px, pz, raio));
				}
				ordenar(saida);
			}
		} else {
			List<Povoado> cidades = new ArrayList<>();
			for (Povoado no : r.povoados().nosPerto(px, pz, raio / Povoados.CELULA_VILA + 1)) {
				boolean serve = DO_METRO.contains(coisa) || DA_RUA.contains(coisa) ? no.tipo() == Povoados.Tipo.METROPOLE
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
				String nome = (c.tipo() == Povoados.Tipo.METROPOLE ? "a metrópole " : "a vila ") + c.x() + ", " + c.z();
				List<IrNaCampanha.Achado> l = new ArrayList<>();
				if (DO_METRO.contains(coisa)) {
					PlantaDaMetropole planta = r.plantaDaMetropole(c);
					if (planta.metro() != null) {
						l.addAll(noMetro(planta.metro(), coisa));
					}
				} else if (DA_RUA.contains(coisa)) {
					l.addAll(daRua(r, c));
				} else {
					Planta planta = c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c) : r.planta(c);
					for (Predio p : planta.predios()) {
						if (serveAoTipo(coisa, p.tipo())) {
							l.addAll(noPredio(r, planta, p, coisa, p.tipo().name().toLowerCase(Locale.ROOT) + ", " + nome));
						}
					}
				}
				saida.addAll(medir(l, px, pz, raio));
				ordenar(saida);
			}
		}
		return saida;
	}

	/** O prédio do tipo pode ter a coisa da cidade? (a conta só nos que podem: a busca não mobilia a cidade inteira). */
	private static boolean serveAoTipo(String coisa, Predio.Tipo t) {
		return switch (coisa) {
			case "seletiva_praca" -> t == Predio.Tipo.PRACA;
			case "seletiva_escola", "mochila_escola" -> t == Predio.Tipo.ESCOLA;
			case "seletiva_shopping", "inox_shopping" -> t == Predio.Tipo.SHOPPING;
			case "seletiva_mercado" -> t == Predio.Tipo.MERCADO;
			case "mochila_quarto" -> t == Predio.Tipo.CASA || t == Predio.Tipo.SOBRADO || t == Predio.Tipo.EDIFICIO;
			default -> t == Predio.Tipo.PRACA || t == Predio.Tipo.ESCOLA || t == Predio.Tipo.SHOPPING || t == Predio.Tipo.CASA;
		};
	}

	/** As lixeiras do metrô (o chão e a parede), estação a estação. */
	static List<IrNaCampanha.Achado> noMetro(PlantaDoMetro metro, String coisa) {
		List<IrNaCampanha.Achado> l = new ArrayList<>();
		for (PlantaDoMetro.Estacao e : metro.estacoes()) {
			PlantaDoMetro.Linha li = metro.linhas().get(e.linha());
			int cx = li.x(e.s(), 0);
			int cz = li.z(e.s(), 0);
			for (Rua4A.NoMetro m : Rua4A.doMetro(metro, cx - 40, cz - 40, cx + 40, cz + 40)) {
				if (m.parede() == coisa.equals("inox_metro")) {
					l.add(achado(m.x(), m.y(), m.z(), m.rumo(), "a lixeira " + m.variante() + (m.parede() ? " na parede" : " no chão") + " do metrô"));
				}
			}
		}
		return l;
	}

	private static final Map<Long, List<IrNaCampanha.Achado>> ABRIGOS = new LinkedHashMap<>(16, 0.75F, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<Long, List<IrNaCampanha.Achado>> mais) {
			return this.size() > GUARDADOS;
		}
	};

	/** As lixeiras de aro dos abrigos da avenida de uma metrópole (o Rua3I.daRua, chunk a chunk), feitas uma vez e guardadas. */
	static List<IrNaCampanha.Achado> daRua(Rodovias r, Povoado c) {
		synchronized (ABRIGOS) {
			List<IrNaCampanha.Achado> l = ABRIGOS.get(c.semente());
			if (l != null) {
				return l;
			}
		}
		List<IrNaCampanha.Achado> l = new ArrayList<>();
		int raio = c.raio() + 16;
		for (int x0 = Math.floorDiv(c.x() - raio, 16) * 16; x0 <= c.x() + raio; x0 += 16) {
			for (int z0 = Math.floorDiv(c.z() - raio, 16) * 16; z0 <= c.z() + raio; z0 += 16) {
				for (Rua3I.Item i : Rua3I.daRua(r, x0, z0)) {
					if (i.mobilia() == Mobilia.LIXEIRA_DE_COLETA_SELETIVA) {
						l.add(achado(i.x(), i.y(), i.z(), i.rumo(), "a lixeira de aro " + i.variante() + " no ponto da avenida"));
					}
				}
			}
		}
		List<IrNaCampanha.Achado> pronta = List.copyOf(l);
		synchronized (ABRIGOS) {
			ABRIGOS.put(c.semente(), pronta);
		}
		return pronta;
	}

	private static double distancia(List<Predio> predios, int px, int pz) {
		double d = Double.MAX_VALUE;
		for (Predio p : predios) {
			d = Math.min(d, Math.hypot((p.x0() + p.x1()) / 2.0 - px, (p.z0() + p.z1()) / 2.0 - pz));
		}
		return d;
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
		boolean longe = DO_AEROPORTO.contains(coisa) || DO_PRESIDIO.contains(coisa) || DA_BASE.contains(coisa) || DA_INDUSTRIA.contains(coisa);
		for (int raio : ateLonge(coisa) ? ALCANCES_DA_BASE : longe ? ALCANCES_LONGE : ALCANCES) {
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
			String falha = "[dd] decoracao4a: só há " + achados.size() + " (" + coisa + ")";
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
		// a câmera não atravessa a parede: anda do alvo para o lado da vista e para antes do primeiro bloco que não é ar; dentro do cômodo (a
		// parede perto), o mais livre dos oito rumos em volta (a lição da 3D: a câmera dentro, de longe o bastante para ver a peça inteira)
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
		String texto = String.format(Locale.ROOT, "[dd] decoracao4a (%s) %d: %s; em (%.1f, %.1f, %.1f), %.0f blocos da origem", coisa, indice, a.texto(),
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
		String texto = String.format(Locale.ROOT, "[dd] decoracao4a a até %d de (%d, %d): %s; as mais perto %s", raio, o[0], o[1], n, maisPerto);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
