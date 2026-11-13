package com.devilsden.dev;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import com.devilsden.carros.Trens;
import com.devilsden.decoracao.Ambiente;
import com.devilsden.decoracao.Comodos;
import com.devilsden.decoracao.Interiores;
import com.devilsden.decoracao.Mobiliar;
import com.devilsden.decoracao.Mobilia;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Rodovias;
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
 * A câmera e a contagem da FRENTE 4S DA DECORAÇÃO PARTE 3 (a onda 4, 12/11/2026; a saúde e a emergência por dentro; proposta do agente):
 * <pre>
 * /dd decoracao4s origem X Z                       a origem fixa das buscas (sem ela, onde o jogador está)
 * /dd decoracao4s ir COISA INDICE VISTA DIST ALT   a câmera a DIST da INDICE-ésima COISA mais perto da origem, ALT acima dela
 * /dd decoracao4s contar RAIO                      quantas de cada coisa a até RAIO (no log e no chat)
 * /dd decoracao4s vitrine | vitrine ver N K        o tablado com uma fileira por bloco novo (VitrineDa4S); a câmera na janela K da fileira N
 * </pre>
 * As COISAS são as linhas da 4S e as variantes que as definem, por lugar: o HOSPITAL (os setores novos e as peças da saúde), a FARMÁCIA, a
 * CONVENIÊNCIA, a DELEGACIA, o QUARTEL, o PRESÍDIO e o ABRIGO DE MANGUEIRA nos públicos e no comércio (e no terminal). As buscas alargam a
 * 2.000, 6.000 e 16.000 (a cidade) e a 4.000, 16.000 e 32.000 (o presídio e o terminal), a cidade mais perto primeiro, até bastar.
 */
final class IrNa4S {
	static final List<String> DO_HOSPITAL = List.of("raio_x", "aparelho_raio_x", "cabecote_pendurado", "coluna_tombada", "negatoscopio_raio_x", "lavanderia",
			"lavadora_aberta", "necroterio", "gaveta_com_saco", "saco_aberto", "corrimao", "corrimao_solto", "prontuarios", "prontuarios_caido",
			"medicacao", "gavetinhas_puxadas", "dobradas", "leito_de_uti", "grade_baixada", "bombas", "desfibrilador", "desfibrilador_caido",
			"respirador", "tubos_soltos", "curativo", "instrumental", "negatoscopio", "filme_no_chao", "coleta", "prancha_solta", "anestesia",
			"fole_murcho", "lavabo", "lavabos_emendados", "balanca", "balanca_sem_haste", "lixeira_de_pedal", "lixeira_aberta", "geladeira_interna");
	static final List<String> DA_FARMACIA = List.of("pressao", "pressao_sem_anel", "geladeira", "geladeira_entreaberta", "expositor",
			"expositor_tombado", "expositor_conveniencia");
	static final List<String> DA_DELEGACIA = List.of("sala_de_provas", "armario_arrombado", "cartorio", "maquina_com_folha", "maquina_coberta",
			"espelho", "espelho_estilhacado", "espelhos_emendados", "regua", "regua_faixas", "tripe", "tripe_caido", "bandeja_delegacia",
			"grade_delegacia");
	static final List<String> DO_PRESIDIO = List.of("costura", "cabeca_caida", "maquina_de_pedal", "maquina_coberta_costura", "lavanderia_presidio",
			"lavadora_presidio", "bandeja", "bandeja_virada", "grade_entortada", "grade_serrada", "porta_arrancada");
	static final List<String> DO_QUARTEL = List.of("epr", "epr_caido", "cilindro_rolado", "mangueira", "mangueira_curva", "mangueira_ponta",
			"mangueira_enrolada", "abrigo_quartel");
	static final List<String> DO_ABRIGO = List.of("abrigo", "abrigo_quebrado", "abrigo_aberto", "abrigo_meio_fora", "abrigo_acionador",
			"abrigo_terminal", "abrigo_metro", "abrigo_industria");
	/** O posto de saúde da 4R por dentro (13/11/2026): as salas pelo meio, a cadeira de dentista e o refletor pendurado. */
	static final List<String> DO_POSTO = List.of("posto_espera", "sala_de_vacina", "sala_de_curativo", "odontologia", "farmacia_basica",
			"consultorio_posto", "dentista", "dentista_refletor");
	static final int[] ALCANCES = {2000, 6000, 16000};
	static final int[] ALCANCES_LONGE = {4000, 16000, 32000};
	private static final List<String> VISTAS = List.of("lado", "outro_lado", "frente", "tras", "diagonal", "diagonal_tras", "cima");
	/** A origem fixa das buscas (a lição da 2A: a busca não anda com a câmera); null, a posição de quem chama. */
	static volatile int[] origem;

	private IrNa4S() {
	}

	static List<String> todas() {
		List<String> l = new ArrayList<>(DO_HOSPITAL);
		l.addAll(DA_FARMACIA);
		l.addAll(DA_DELEGACIA);
		l.addAll(DO_PRESIDIO);
		l.addAll(DO_QUARTEL);
		l.addAll(DO_ABRIGO);
		l.addAll(DO_POSTO);
		return l;
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		var ir = Commands.literal("ir");
		for (String coisa : todas()) {
			ir.then(Commands.literal(coisa).then(Commands.argument("indice", IntegerArgumentType.integer(0, 500)).then(Commands.argument("vista",
					StringArgumentType.word()).then(Commands.argument("distancia", IntegerArgumentType.integer(0, 600)).then(Commands.argument("altura",
							IntegerArgumentType.integer(-20, 400)).executes(c -> ir(c, coisa)))))));
		}
		dispatcher.register(Commands.literal("dd").then(Commands.literal("decoracao4s").then(ir)
				.then(Commands.literal("contar").then(Commands.argument("raio", IntegerArgumentType.integer(64, 32000)).executes(IrNa4S::contar)))
				.then(Commands.literal("origem").then(Commands.argument("x", IntegerArgumentType.integer()).then(Commands.argument("z",
						IntegerArgumentType.integer()).executes(c -> {
							origem = new int[] {IntegerArgumentType.getInteger(c, "x"), IntegerArgumentType.getInteger(c, "z")};
							c.getSource().sendSuccess(() -> Component.literal("[dd] decoracao4s: a origem em " + origem[0] + ", " + origem[1]), false);
							return 1;
						})))).then(Commands.literal("vitrine").executes(VitrineDa4S::vitrine).then(Commands.literal("ver").then(Commands.argument("n",
								IntegerArgumentType.integer(0, 60)).then(Commands.argument("k", IntegerArgumentType.integer(0, 12)).executes(VitrineDa4S::ver)))))));
	}

	private static IrNaCampanha.Achado achado(double x, double y, double z, int rumo, String texto) {
		return new IrNaCampanha.Achado(new double[] {x + 0.5, y, z + 0.5}, IrNaRua3R.yawDoRumo(rumo), texto, 0);
	}

	/** A coisa é o cômodo (o meio dele) e não uma peça? */
	static boolean eComodo(String coisa) {
		return switch (coisa) {
			case "raio_x", "lavanderia", "necroterio", "sala_de_provas", "cartorio", "costura", "lavanderia_presidio", "posto_espera", "sala_de_vacina",
					"sala_de_curativo", "odontologia", "farmacia_basica", "consultorio_posto" -> true;
			default -> false;
		};
	}

	/** O ambiente do cômodo da coisa (as que são o cômodo), ou null. */
	static Ambiente comodo(String coisa) {
		return switch (coisa) {
			case "raio_x" -> Ambiente.RAIO_X;
			case "lavanderia" -> Ambiente.LAVANDERIA_HOSPITALAR;
			case "necroterio" -> Ambiente.NECROTERIO;
			case "sala_de_provas" -> Ambiente.SALA_DE_PROVAS;
			case "cartorio" -> Ambiente.CARTORIO;
			case "costura" -> Ambiente.OFICINA_DE_COSTURA;
			case "lavanderia_presidio" -> Ambiente.LAVANDERIA_DO_PRESIDIO;
			case "posto_espera" -> Ambiente.ESPERA_DO_POSTO;
			case "sala_de_vacina" -> Ambiente.SALA_DE_VACINA;
			case "sala_de_curativo" -> Ambiente.SALA_DE_CURATIVO;
			case "odontologia" -> Ambiente.ODONTOLOGIA;
			case "farmacia_basica" -> Ambiente.FARMACIA_BASICA;
			case "consultorio_posto" -> Ambiente.CONSULTORIO;
			default -> null;
		};
	}

	/** O móvel 'm' (no ambiente dele) mostra a coisa? */
	static boolean serve(Interiores.Movel m, Ambiente am, String coisa) {
		Mobilia mo = m.mobilia();
		int v = m.variante();
		return switch (coisa) {
			case "aparelho_raio_x" -> mo == Mobilia.APARELHO_DE_RAIO_X && v == 0 && !m.pes();
			case "cabecote_pendurado" -> mo == Mobilia.APARELHO_DE_RAIO_X && v == 1 && !m.pes();
			case "coluna_tombada" -> mo == Mobilia.APARELHO_DE_RAIO_X && v == 2 && !m.pes();
			case "negatoscopio_raio_x" -> mo == Mobilia.NEGATOSCOPIO && am == Ambiente.RAIO_X && v >= 1 && v <= 4;
			case "lavadora_aberta" -> mo == Mobilia.LAVADORA_INDUSTRIAL && (v == 1 || v == 3);
			case "gaveta_com_saco" -> mo == Mobilia.CAMARA_FRIA_DE_GAVETAS && v == 2;
			case "saco_aberto" -> mo == Mobilia.CAMARA_FRIA_DE_GAVETAS && v == 6;
			case "corrimao" -> mo == Mobilia.CORRIMAO_DE_PAREDE && v < 8;
			case "corrimao_solto" -> mo == Mobilia.CORRIMAO_DE_PAREDE && v == 9;
			case "prontuarios" -> mo == Mobilia.PORTA_PRONTUARIOS && v <= 1;
			case "prontuarios_caido" -> mo == Mobilia.PORTA_PRONTUARIOS && v == 3;
			case "medicacao" -> mo == Mobilia.CARRO_DE_MEDICACAO;
			case "gavetinhas_puxadas" -> mo == Mobilia.CARRO_DE_MEDICACAO && v == 1;
			case "dobradas" -> mo == Mobilia.CADEIRA_DE_RODAS && (v == 1 || v == 2);
			case "leito_de_uti" -> mo == Mobilia.CAMA_HOSPITALAR && v == 1 && !m.pes();
			case "grade_baixada" -> mo == Mobilia.CAMA_HOSPITALAR && v == 2 && !m.pes();
			case "bombas" -> mo == Mobilia.SUPORTE_DE_SORO && v >= 1;
			case "desfibrilador" -> mo == Mobilia.CARRINHO_DE_EMERGENCIA && v == 1;
			case "desfibrilador_caido" -> mo == Mobilia.CARRINHO_DE_EMERGENCIA && v == 2;
			case "respirador" -> mo == Mobilia.RESPIRADOR && v == 0;
			case "tubos_soltos" -> mo == Mobilia.RESPIRADOR && v == 1;
			case "curativo" -> mo == Mobilia.CARRINHO_DE_CURATIVO && v == 0;
			case "instrumental" -> mo == Mobilia.CARRINHO_DE_CURATIVO && v == 1;
			case "negatoscopio" -> mo == Mobilia.NEGATOSCOPIO && am == Ambiente.CONSULTORIO && v >= 1 && v <= 4;
			case "filme_no_chao" -> mo == Mobilia.NEGATOSCOPIO && v == 5;
			case "coleta" -> mo == Mobilia.CADEIRA_DE_COLETA && v <= 1;
			case "prancha_solta" -> mo == Mobilia.CADEIRA_DE_COLETA && v == 2;
			case "anestesia" -> mo == Mobilia.CARRO_DE_ANESTESIA && v == 0;
			case "fole_murcho" -> mo == Mobilia.CARRO_DE_ANESTESIA && v == 1;
			case "lavabo" -> mo == Mobilia.LAVABO_CIRURGICO;
			// (a ponta de 2 ou de 3 emendados: o do meio, só nos de 3, não se achou a 16.000 no mundo das rodadas)
			case "lavabos_emendados" -> mo == Mobilia.LAVABO_CIRURGICO && v >= 1 && v <= 3;
			case "balanca" -> mo == Mobilia.BALANCA_ANTROPOMETRICA && v == 0;
			case "balanca_sem_haste" -> mo == Mobilia.BALANCA_ANTROPOMETRICA && v == 1;
			case "lixeira_de_pedal" -> mo == Mobilia.LIXEIRA_DE_PEDAL && v <= 2;
			case "lixeira_aberta" -> mo == Mobilia.LIXEIRA_DE_PEDAL && v >= 3;
			case "geladeira_interna" -> mo == Mobilia.GELADEIRA_DE_VACINAS && am != Ambiente.FARMACIA;
			case "pressao" -> mo == Mobilia.CADEIRA_DE_PRESSAO && v <= 1;
			case "pressao_sem_anel" -> mo == Mobilia.CADEIRA_DE_PRESSAO && v >= 2;
			case "geladeira" -> mo == Mobilia.GELADEIRA_DE_VACINAS && am == Ambiente.FARMACIA;
			case "geladeira_entreaberta" -> mo == Mobilia.GELADEIRA_DE_VACINAS && v == 1;
			case "expositor" -> mo == Mobilia.EXPOSITOR_GIRATORIO && am == Ambiente.FARMACIA && v <= 3;
			case "expositor_tombado" -> mo == Mobilia.EXPOSITOR_GIRATORIO && v == 4;
			case "expositor_conveniencia" -> mo == Mobilia.EXPOSITOR_GIRATORIO && am == Ambiente.VENDINHA;
			case "armario_arrombado" -> mo == Mobilia.ARMARIO_DE_PROVAS && v == 1;
			case "maquina_com_folha" -> mo == Mobilia.MESA_DE_ESCRITORIO && (v == 7 || v == 10);
			case "maquina_coberta" -> mo == Mobilia.MESA_DE_ESCRITORIO && v == 9;
			case "espelho" -> mo == Mobilia.ESPELHO_FALSO && v < 4;
			case "espelho_estilhacado" -> mo == Mobilia.ESPELHO_FALSO && v >= 8 && v <= 11;
			// (uma ponta dos emendados de 2 ou de 3: o do meio, só nos de 3, não se achou a 16.000 no mundo das rodadas)
			case "espelhos_emendados" -> mo == Mobilia.ESPELHO_FALSO && v < 12 && v % 4 != 0;
			case "regua" -> mo == Mobilia.REGUA_DE_ALTURA && v == 0;
			case "regua_faixas" -> mo == Mobilia.REGUA_DE_ALTURA && v == 1;
			case "tripe" -> mo == Mobilia.TRIPE_DE_CAMERA && v == 0;
			case "tripe_caido" -> mo == Mobilia.TRIPE_DE_CAMERA && v == 2;
			case "bandeja_delegacia" -> mo == Mobilia.BANDEJA_DA_CELA;
			case "grade_delegacia" -> (mo == Mobilia.GRADE_DE_CELA || mo == Mobilia.PORTA_DE_CELA) && v >= 1;
			case "cabeca_caida" -> mo == Mobilia.MAQUINA_DE_COSTURA && (v == 1 || v == 3);
			case "maquina_de_pedal" -> mo == Mobilia.MAQUINA_DE_COSTURA && v == 2;
			case "maquina_coberta_costura" -> mo == Mobilia.MAQUINA_DE_COSTURA && v == 4;
			case "bandeja" -> mo == Mobilia.BANDEJA_DA_CELA && v == 0;
			case "bandeja_virada" -> mo == Mobilia.BANDEJA_DA_CELA && v != 0;
			case "grade_entortada" -> mo == Mobilia.GRADE_DE_CELA && v == 1;
			case "grade_serrada" -> mo == Mobilia.GRADE_DE_CELA && v == 2;
			case "porta_arrancada" -> mo == Mobilia.PORTA_DE_CELA && v == 1;
			case "epr" -> mo == Mobilia.SUPORTE_DE_EPR && v <= 2;
			case "epr_caido" -> mo == Mobilia.SUPORTE_DE_EPR && v == 3;
			case "cilindro_rolado" -> mo == Mobilia.SUPORTE_DE_EPR && v == 6;
			case "mangueira" -> mo == Mobilia.MANGUEIRA_ESTENDIDA && (v == 0 || v == 2);
			case "mangueira_curva" -> mo == Mobilia.MANGUEIRA_ESTENDIDA && (v == 1 || v == 8);
			case "mangueira_ponta" -> mo == Mobilia.MANGUEIRA_ESTENDIDA && (v == 3 || v == 9);
			case "mangueira_enrolada" -> mo == Mobilia.MANGUEIRA_ESTENDIDA && v == 5;
			case "abrigo_quartel" -> mo == Mobilia.ABRIGO_DE_MANGUEIRA && am == Ambiente.GARAGEM_DOS_BOMBEIROS;
			case "abrigo" -> mo == Mobilia.ABRIGO_DE_MANGUEIRA && v == 0;
			case "abrigo_quebrado" -> mo == Mobilia.ABRIGO_DE_MANGUEIRA && v == 1;
			case "abrigo_aberto" -> mo == Mobilia.ABRIGO_DE_MANGUEIRA && (v == 2 || v == 3);
			case "abrigo_meio_fora" -> mo == Mobilia.ABRIGO_DE_MANGUEIRA && v == 4;
			case "abrigo_acionador" -> mo == Mobilia.ABRIGO_DE_MANGUEIRA && v == 5;
			case "abrigo_terminal" -> mo == Mobilia.ABRIGO_DE_MANGUEIRA && (am == Ambiente.SAGUAO || am == Ambiente.ESPERA);
			case "lavadora_presidio" -> mo == Mobilia.LAVADORA_INDUSTRIAL && am == Ambiente.LAVANDERIA_DO_PRESIDIO;
			case "dentista" -> mo == Mobilia.CADEIRA_DE_DENTISTA && !m.pes();
			case "dentista_refletor" -> mo == Mobilia.CADEIRA_DE_DENTISTA && v == 2 && !m.pes();
			default -> false;
		};
	}

	/** Os tipos de prédio da coisa (a conta só nos que podem: a busca não mobilia a cidade inteira). */
	static boolean serveAoTipo(String coisa, Predio.Tipo t) {
		if (DO_HOSPITAL.contains(coisa)) {
			return t == Predio.Tipo.HOSPITAL;
		}
		if (DA_FARMACIA.contains(coisa)) {
			return coisa.equals("expositor_conveniencia") ? t == Predio.Tipo.CONVENIENCIA || t == Predio.Tipo.POSTO : t == Predio.Tipo.FARMACIA;
		}
		if (DA_DELEGACIA.contains(coisa)) {
			return t == Predio.Tipo.DELEGACIA;
		}
		if (DO_QUARTEL.contains(coisa)) {
			return t == Predio.Tipo.BOMBEIROS;
		}
		if (DO_POSTO.contains(coisa)) {
			return t == Predio.Tipo.POSTO_DE_SAUDE;
		}
		return switch (coisa) {
			case "abrigo", "abrigo_quebrado", "abrigo_aberto", "abrigo_meio_fora", "abrigo_acionador" -> t == Predio.Tipo.SHOPPING
					|| t == Predio.Tipo.BANCO || t == Predio.Tipo.MERCADO || t == Predio.Tipo.ESCOLA || t == Predio.Tipo.HOSPITAL
					|| t == Predio.Tipo.DELEGACIA;
			default -> false;
		};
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

	/** As coisas de um prédio (o Mobiliado guardado do Mobiliar): a peça (o lugar dela) ou o cômodo (a célula do meio dele). */
	static List<IrNaCampanha.Achado> noPredio(Rodovias r, Planta planta, Predio p, String coisa, String onde) {
		List<IrNaCampanha.Achado> l = new ArrayList<>();
		Interiores.Mobiliado mob = Mobiliar.mobiliadoDoPredio(r, planta, p);
		Volume v = r.volume(p, planta.explosoes());
		List<Comodos.Comodo> comodos = Interiores.comodos(p, v);
		Ambiente doComodo = comodo(coisa);
		if (doComodo != null) {
			for (int k = 0; k < comodos.size() && k < mob.ambientes().size(); k++) {
				if (mob.ambientes().get(k) != doComodo) {
					continue;
				}
				Comodos.Comodo c = comodos.get(k);
				double mx = 0;
				double mz = 0;
				for (int i : c.celulas) {
					mx += i % c.largura;
					mz += i / c.largura;
				}
				int n = Math.max(1, c.celulas.length);
				int melhor = c.celulas[0];
				double d = Double.MAX_VALUE;
				for (int i : c.celulas) {
					double di = Math.hypot(i % c.largura - mx / n, i / c.largura - mz / n);
					if (di < d) {
						d = di;
						melhor = i;
					}
				}
				l.add(achado(p.x0() + melhor % c.largura, p.piso() + c.y, p.z0() + melhor / c.largura, 0,
						doComodo.name().toLowerCase(Locale.ROOT) + " de " + c.tamanho() + " células (" + onde + ")"));
			}
			return l;
		}
		for (Interiores.Movel m : mob.moveis()) {
			Ambiente am = ambiente(p, comodos, mob, m);
			if (serve(m, am, coisa)) {
				// o de parede fica no bloco de cima do piso: a câmera olha para ele
				int dy = m.mobilia().naParede() && !m.mobilia().noChaoNaVariante(m.variante()) ? 1 : 0;
				l.add(achado(m.x(), m.y() + dy, m.z(), m.rumo(), m.mobilia().id() + " " + m.variante() + " (" + am.name().toLowerCase(Locale.ROOT) + ", "
						+ onde + ")"));
			}
		}
		return l;
	}

	// ============================================================================================ a busca

	/** As coisas a até 'raio' de (px, pz), da mais perto para a mais longe (o lugar mais perto primeiro, até bastar). */
	static List<IrNaCampanha.Achado> achar(Rodovias r, String coisa, int px, int pz, int raio, int bastam) {
		List<IrNaCampanha.Achado> saida = new ArrayList<>();
		if (DO_PRESIDIO.contains(coisa)) {
			for (PlantaDoPresidio pl : r.presidios().perto(px - raio, pz - raio, px + raio, pz + raio, 0)) {
				for (Predio p : pl.predios()) {
					if (p.tipo() == Predio.Tipo.PRESIDIO) {
						saida.addAll(medir(noPredio(r, pl, p, coisa, "o presídio"), px, pz, raio));
					}
				}
			}
			ordenar(saida);
			return saida;
		}
		if (coisa.equals("abrigo_industria")) {
			// o abrigo nos galpões da indústria (os de parede do Industria3I.daParedeNoMundo), o distrito mais perto primeiro
			List<com.devilsden.ruinas.industria.PlantaDaIndustria> distritos = new ArrayList<>(com.devilsden.ruinas.industria.IndustriasDoMundo
					.de(r, r.vulcoes()).perto(px - raio, pz - raio, px + raio, pz + raio, 0));
			distritos.sort((a, b) -> Double.compare(Math.hypot(a.entrada().x0() - px, a.entrada().z0() - pz), Math.hypot(b.entrada().x0() - px,
					b.entrada().z0() - pz)));
			for (com.devilsden.ruinas.industria.PlantaDaIndustria p : distritos) {
				if (bastou(saida, bastam, Math.hypot(p.entrada().x0() - px, p.entrada().z0() - pz) - 400)) {
					break;
				}
				List<IrNaCampanha.Achado> l = new ArrayList<>();
				for (com.devilsden.ruinas.industria.PlantaDaIndustria.LoteNoMundo lote : p.lotes()) {
					for (com.devilsden.decoracao.Industria3I.NaParede w : com.devilsden.decoracao.Industria3I.daParedeNoMundo(lote.colocada(),
							com.devilsden.decoracao.InterioresDaIndustria.deQue(lote.tipo()), lote.estado())) {
						if (w.mobilia() == Mobilia.ABRIGO_DE_MANGUEIRA) {
							l.add(achado(w.x(), w.y() + 1, w.z(), w.rumo(), "o abrigo " + w.variante() + " no galpão (o lote "
									+ lote.tipo().name().toLowerCase(Locale.ROOT) + ")"));
						}
					}
				}
				saida.addAll(medir(l, px, pz, raio));
				ordenar(saida);
			}
			return saida;
		}
		if (coisa.equals("abrigo_metro")) {
			// o abrigo nas paredes de azulejo do metrô (o Emergencia4S.doMetro, estação a estação), nas metrópoles perto
			for (Povoado c : r.povoados().nosPerto(px, pz, raio / Povoados.CELULA_VILA + 1)) {
				if (c.tipo() != Povoados.Tipo.METROPOLE || c.distancia(px, pz) > raio + c.raio()) {
					continue;
				}
				com.devilsden.ruinas.cidade.PlantaDoMetro metro = r.plantaDaMetropole(c).metro();
				if (metro == null) {
					continue;
				}
				List<IrNaCampanha.Achado> l = new ArrayList<>();
				// (as caixas de 80 das estações vizinhas se cruzam: o mesmo abrigo uma vez só)
				java.util.Set<String> vistos = new java.util.HashSet<>();
				for (com.devilsden.ruinas.cidade.PlantaDoMetro.Estacao e : metro.estacoes()) {
					com.devilsden.ruinas.cidade.PlantaDoMetro.Linha li = metro.linhas().get(e.linha());
					int cx = li.x(e.s(), 0);
					int cz = li.z(e.s(), 0);
					for (Interiores.Movel m : com.devilsden.decoracao.Emergencia4S.doMetro(metro, cx - 40, cz - 40, cx + 40, cz + 40)) {
						if (vistos.add(m.x() + "," + m.y() + "," + m.z())) {
							l.add(achado(m.x(), m.y() + 1, m.z(), m.rumo(), "o abrigo " + m.variante() + " na parede do metrô"));
						}
					}
				}
				saida.addAll(medir(l, px, pz, raio));
			}
			ordenar(saida);
			return saida;
		}
		if (coisa.equals("abrigo_terminal")) {
			List<PlantaDoAeroporto> aeroportos = new ArrayList<>(r.aeroportos().perto(px - raio, pz - raio, px + raio, pz + raio, 0));
			aeroportos.sort((a, b) -> Double.compare(distancia(a.predios(), px, pz), distancia(b.predios(), px, pz)));
			for (PlantaDoAeroporto pa : aeroportos) {
				if (bastou(saida, bastam, distancia(pa.predios(), px, pz) - 400)) {
					break;
				}
				for (Predio p : pa.predios()) {
					if (p.tipo() == Predio.Tipo.TERMINAL) {
						saida.addAll(medir(noPredio(r, pa, p, coisa, "o terminal"), px, pz, raio));
					}
				}
				ordenar(saida);
			}
			return saida;
		}
		List<Povoado> cidades = new ArrayList<>();
		for (Povoado no : r.povoados().nosPerto(px, pz, raio / Povoados.CELULA_VILA + 1)) {
			if ((no.tipo() == Povoados.Tipo.METROPOLE || no.tipo() == Povoados.Tipo.VILA) && no.distancia(px, pz) <= raio + no.raio()) {
				cidades.add(no);
			}
		}
		cidades.sort((a, b) -> Double.compare(a.distancia(px, pz), b.distancia(px, pz)));
		for (Povoado c : cidades) {
			if (bastou(saida, bastam, c.distancia(px, pz) - c.raio())) {
				break;
			}
			String nome = (c.tipo() == Povoados.Tipo.METROPOLE ? "a metrópole " : "a vila ") + c.x() + ", " + c.z();
			Planta planta = c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c) : r.planta(c);
			List<IrNaCampanha.Achado> l = new ArrayList<>();
			for (Predio p : planta.predios()) {
				if (serveAoTipo(coisa, p.tipo())) {
					l.addAll(noPredio(r, planta, p, coisa, p.tipo().name().toLowerCase(Locale.ROOT) + ", " + nome));
				}
			}
			saida.addAll(medir(l, px, pz, raio));
			ordenar(saida);
		}
		return saida;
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

	/**
	 * As coisas da cidade que as rodadas de 13/11/2026 não acharam a 16.000 da metrópole das rodadas (o necrotério: a primeira gaveta com o
	 * saco a 13.568 blocos; a sala de provas a 15.585; as variantes raras do interrogatório e da garagem do quartel): a busca delas vai longe.
	 */
	static final java.util.Set<String> RAROS_NO_MUNDO = java.util.Set.of("necroterio", "gaveta_com_saco", "saco_aberto", "sala_de_provas",
			"armario_arrombado", "cartorio", "espelho_estilhacado", "espelhos_emendados", "epr_caido", "cilindro_rolado", "mangueira_enrolada");

	/** A busca que alarga até achar o INDICE-ésimo (o que o comando e o teste usam). */
	static List<IrNaCampanha.Achado> nasBuscas(Rodovias r, String coisa, int px, int pz, int indice) {
		List<IrNaCampanha.Achado> achados = List.of();
		boolean longe = DO_PRESIDIO.contains(coisa) || coisa.equals("abrigo_terminal") || coisa.equals("abrigo_metro") || coisa.equals("abrigo_industria")
				|| RAROS_NO_MUNDO.contains(coisa);
		for (int raio : longe ? ALCANCES_LONGE : ALCANCES) {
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
			String falha = "[dd] decoracao4s: só há " + achados.size() + " (" + coisa + ")";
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
		String texto = String.format(Locale.ROOT, "[dd] decoracao4s (%s) %d: %s; em (%.1f, %.1f, %.1f), %.0f blocos da origem", coisa, indice, a.texto(),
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
		String texto = String.format(Locale.ROOT, "[dd] decoracao4s a até %d de (%d, %d): %s; as mais perto %s", raio, o[0], o[1], n, maisPerto);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
