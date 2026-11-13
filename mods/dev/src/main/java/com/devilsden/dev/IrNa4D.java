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
import com.devilsden.decoracao.Mobiliar;
import com.devilsden.decoracao.Mobilia;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.PlantaDaEstacao;
import com.devilsden.ruinas.cidade.PlantaDoTerminal;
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
 * A câmera e a contagem da FRENTE 4D DA DECORAÇÃO PARTE 3 (a onda 4, 13/11/2026; o comércio, o escritório e o banco, a casa e a garagem, a
 * praça, a escola, a igreja e a estação por dentro; proposta do agente):
 * <pre>
 * /dd decoracao4d origem X Z                       a origem fixa das buscas (sem ela, onde o jogador está)
 * /dd decoracao4d ir COISA INDICE VISTA DIST ALT   a câmera a DIST da INDICE-ésima COISA mais perto da origem, ALT acima dela
 * /dd decoracao4d contar RAIO                      quantas de cada coisa a até RAIO (no log e no chat)
 * /dd decoracao4d vitrine | vitrine ver N K        o tablado com uma fileira por bloco novo (VitrineDa4D); a câmera na janela K da fileira N
 * </pre>
 * As COISAS são as linhas da 4D e as variantes que as definem, cada uma com os tipos de prédio dela: as das cidades (a metrópole e a vila, a
 * mais perto primeiro), as do presídio, as da estação e da plataforma (as estações das vilas) e as do armazém (o terminal de cargas). As
 * buscas alargam a 2.000, 6.000 e 16.000 (e 4.000, 16.000 e 32.000 as raras), até bastar.
 */
final class IrNa4D {
	/** Uma coisa: os tipos de prédio onde ela pode estar e o que serve (o móvel, o ambiente dele). */
	record Coisa(Set<Predio.Tipo> tipos, java.util.function.BiPredicate<Interiores.Movel, Ambiente> serve) {
	}

	private static final Set<Predio.Tipo> LOJAS = Set.of(Predio.Tipo.LOJA, Predio.Tipo.SHOPPING, Predio.Tipo.CONVENIENCIA, Predio.Tipo.POSTO,
			Predio.Tipo.EDIFICIO, Predio.Tipo.TORRE);
	private static final Set<Predio.Tipo> CASAS = Set.of(Predio.Tipo.CASA, Predio.Tipo.SOBRADO, Predio.Tipo.EDIFICIO);
	private static final Set<Predio.Tipo> ESCRITORIOS = Set.of(Predio.Tipo.TORRE, Predio.Tipo.BANCO, Predio.Tipo.EDIFICIO);
	/** As coisas, na ordem do comando. */
	static final Map<String, Coisa> COISAS = coisas();

	static final int[] ALCANCES = {2000, 6000, 16000};
	static final int[] ALCANCES_LONGE = {4000, 16000, 32000};
	private static final List<String> VISTAS = List.of("lado", "outro_lado", "frente", "tras", "diagonal", "diagonal_tras", "cima");
	/** O que fica no alto (a coifa na parede, o forro pendurado): a câmera anda na altura do piso, dois abaixo, e olha para cima. */
	private static final java.util.Set<String> ALTOS = java.util.Set.of("coifa", "coifa_torta", "coifa_sem_filtros", "coifa_gordura", "forro_pendurado");
	/** A origem fixa das buscas (a lição da 2A: a busca não anda com a câmera); null, a posição de quem chama. */
	static volatile int[] origem;

	private IrNa4D() {
	}

	private static void c(Map<String, Coisa> l, String nome, Set<Predio.Tipo> tipos, java.util.function.BiPredicate<Interiores.Movel, Ambiente> serve) {
		l.put(nome, new Coisa(tipos, serve));
	}

	private static Map<String, Coisa> coisas() {
		Map<String, Coisa> l = new LinkedHashMap<>();
		Set<Predio.Tipo> mercado = Set.of(Predio.Tipo.MERCADO);
		Set<Predio.Tipo> loja = Set.of(Predio.Tipo.LOJA);
		// o comércio
		c(l, "fila_de_carrinhos", mercado, (m, a) -> m.mobilia() == Mobilia.CARRINHO_DE_COMPRAS && m.variante() == 1 && m.estado() != Mobilia.Estado.TOMBADO);
		c(l, "fila_com_vao", mercado, (m, a) -> m.mobilia() == Mobilia.CARRINHO_DE_COMPRAS && m.variante() == 2);
		c(l, "fila_torta", mercado, (m, a) -> m.mobilia() == Mobilia.CARRINHO_DE_COMPRAS && m.variante() == 3);
		c(l, "fila_tombada", mercado, (m, a) -> m.mobilia() == Mobilia.CARRINHO_DE_COMPRAS && m.variante() >= 1 && m.variante() <= 3
				&& m.estado() == Mobilia.Estado.TOMBADO);
		c(l, "carrinho_com_compras", mercado, (m, a) -> m.mobilia() == Mobilia.CARRINHO_DE_COMPRAS && m.variante() == 4);
		c(l, "carrinho_sem_roda", mercado, (m, a) -> m.mobilia() == Mobilia.CARRINHO_DE_COMPRAS && m.variante() == 5);
		c(l, "carrinho_amassado", mercado, (m, a) -> m.mobilia() == Mobilia.CARRINHO_DE_COMPRAS && m.variante() == 6);
		c(l, "trilho", loja, (m, a) -> m.mobilia() == Mobilia.TRILHO_DE_GANCHOS && m.variante() <= 1);
		c(l, "trilho_faltando", loja, (m, a) -> m.mobilia() == Mobilia.TRILHO_DE_GANCHOS && (m.variante() == 2 || m.variante() == 6));
		c(l, "trilho_solto", loja, (m, a) -> m.mobilia() == Mobilia.TRILHO_DE_GANCHOS && m.variante() == 3);
		c(l, "trilho_ferrugem", loja, (m, a) -> m.mobilia() == Mobilia.TRILHO_DE_GANCHOS && m.variante() == 4);
		c(l, "ganchos_no_chao", loja, (m, a) -> m.mobilia() == Mobilia.TRILHO_DE_GANCHOS && m.variante() == 5);
		c(l, "expositor", loja, (m, a) -> m.mobilia() == Mobilia.EXPOSITOR_DE_PAES && a == Ambiente.PADARIA && m.variante() == 0
				&& m.estado() != Mobilia.Estado.TOMBADO);
		c(l, "expositor_faltando", loja, (m, a) -> m.mobilia() == Mobilia.EXPOSITOR_DE_PAES && m.variante() == 1);
		c(l, "expositor_cesto_caido", loja, (m, a) -> m.mobilia() == Mobilia.EXPOSITOR_DE_PAES && m.variante() == 2);
		c(l, "expositor_tombado", loja, (m, a) -> m.mobilia() == Mobilia.EXPOSITOR_DE_PAES && m.estado() == Mobilia.Estado.TOMBADO);
		c(l, "expositor_vendinha", LOJAS, (m, a) -> m.mobilia() == Mobilia.EXPOSITOR_DE_PAES && (a == Ambiente.VENDINHA || a == Ambiente.LANCHONETE));
		c(l, "assadeiras", loja, (m, a) -> m.mobilia() == Mobilia.CARRINHO_DE_ASSADEIRAS && m.variante() <= 2);
		c(l, "assadeiras_leque", loja, (m, a) -> m.mobilia() == Mobilia.CARRINHO_DE_ASSADEIRAS && m.variante() == 3);
		c(l, "assadeiras_adernado", loja, (m, a) -> m.mobilia() == Mobilia.CARRINHO_DE_ASSADEIRAS && m.variante() == 4);
		c(l, "assadeiras_cozinha", loja, (m, a) -> m.mobilia() == Mobilia.CARRINHO_DE_ASSADEIRAS && a == Ambiente.RESTAURANTE);
		c(l, "latas", loja, (m, a) -> m.mobilia() == Mobilia.LATAS_DE_TINTA && m.variante() <= 2 && a == Ambiente.MATERIAL_DE_CONSTRUCAO);
		c(l, "latas_abertas", loja, (m, a) -> m.mobilia() == Mobilia.LATAS_DE_TINTA && (m.variante() == 3 || m.variante() == 4));
		c(l, "latas_tombadas", loja, (m, a) -> m.mobilia() == Mobilia.LATAS_DE_TINTA && (m.variante() == 5 || m.variante() == 6));
		c(l, "lata_amassada", loja, (m, a) -> m.mobilia() == Mobilia.LATAS_DE_TINTA && m.variante() == 7);
		c(l, "latas_obra", Set.of(Predio.Tipo.ESQUELETO), (m, a) -> m.mobilia() == Mobilia.LATAS_DE_TINTA);
		c(l, "bancada", loja, (m, a) -> m.mobilia() == Mobilia.BANCADA_DE_INOX && m.variante() <= 2);
		c(l, "bancada_prateleira_caida", loja, (m, a) -> m.mobilia() == Mobilia.BANCADA_DE_INOX && m.variante() == 3);
		c(l, "bancada_panela_no_chao", loja, (m, a) -> m.mobilia() == Mobilia.BANCADA_DE_INOX && m.variante() == 4);
		c(l, "coifa", loja, (m, a) -> m.mobilia() == Mobilia.COIFA && m.estado() != Mobilia.Estado.TOMBADO && m.variante() == 0);
		c(l, "coifa_torta", loja, (m, a) -> m.mobilia() == Mobilia.COIFA && m.estado() != Mobilia.Estado.TOMBADO && m.variante() == 1);
		c(l, "coifa_sem_filtros", loja, (m, a) -> m.mobilia() == Mobilia.COIFA && m.estado() != Mobilia.Estado.TOMBADO && m.variante() == 2);
		c(l, "coifa_gordura", loja, (m, a) -> m.mobilia() == Mobilia.COIFA && m.estado() != Mobilia.Estado.TOMBADO && m.variante() == 3);
		c(l, "coifa_caida", loja, (m, a) -> m.mobilia() == Mobilia.COIFA && m.estado() == Mobilia.Estado.TOMBADO);
		c(l, "moenda", Set.of(Predio.Tipo.FEIRA), (m, a) -> m.mobilia() == Mobilia.MOENDA_DE_CANA && (m.variante() == 0 || m.variante() == 5));
		c(l, "moenda_sem_motor", Set.of(Predio.Tipo.FEIRA), (m, a) -> m.mobilia() == Mobilia.MOENDA_DE_CANA && m.variante() == 1);
		c(l, "moenda_tombada", Set.of(Predio.Tipo.FEIRA), (m, a) -> m.mobilia() == Mobilia.MOENDA_DE_CANA && m.variante() == 2);
		c(l, "moenda_manual", Set.of(Predio.Tipo.FEIRA), (m, a) -> m.mobilia() == Mobilia.MOENDA_DE_CANA && (m.variante() == 3 || m.variante() == 6));
		c(l, "moenda_bagaco", Set.of(Predio.Tipo.FEIRA), (m, a) -> m.mobilia() == Mobilia.MOENDA_DE_CANA && m.variante() == 4);
		c(l, "chopeira", loja, (m, a) -> m.mobilia() == Mobilia.BALCAO && m.variante() == 4);
		c(l, "chopeira_sem_torneira", loja, (m, a) -> m.mobilia() == Mobilia.BALCAO && m.variante() == 5);
		c(l, "cafeteira", loja, (m, a) -> m.mobilia() == Mobilia.BALCAO && m.variante() == 6);
		c(l, "cafeteira_sem_xicaras", loja, (m, a) -> m.mobilia() == Mobilia.BALCAO && m.variante() == 7);
		c(l, "roupas_loja", LOJAS, (m, a) -> m.mobilia() == Mobilia.ROUPAS_NO_CHAO && a == Ambiente.LOJA_DE_ROUPA);
		c(l, "roupas_quarto", CASAS, (m, a) -> m.mobilia() == Mobilia.ROUPAS_NO_CHAO && a == Ambiente.QUARTO && m.variante() != 4);
		c(l, "roupas_guarda_roupa", CASAS, (m, a) -> m.mobilia() == Mobilia.ROUPAS_NO_CHAO && m.variante() == 4);
		c(l, "roupas_lavanderia", LOJAS, (m, a) -> m.mobilia() == Mobilia.ROUPAS_NO_CHAO && a == Ambiente.LAVANDERIA);
		// o escritório e o banco
		c(l, "persiana", ESCRITORIOS, (m, a) -> m.mobilia() == Mobilia.PERSIANA && (m.variante() == 0 || m.variante() == 4));
		c(l, "persiana_meia", ESCRITORIOS, (m, a) -> m.mobilia() == Mobilia.PERSIANA && (m.variante() == 1 || m.variante() == 5));
		c(l, "persiana_torta", ESCRITORIOS, (m, a) -> m.mobilia() == Mobilia.PERSIANA && m.variante() == 2);
		c(l, "persiana_caida", ESCRITORIOS, (m, a) -> m.mobilia() == Mobilia.PERSIANA && m.variante() == 3);
		c(l, "caixas_de_arquivo", ESCRITORIOS, (m, a) -> m.mobilia() == Mobilia.CAIXAS_DE_ARQUIVO && m.variante() != 3 && a != Ambiente.GARAGEM);
		c(l, "caixas_desabadas", ESCRITORIOS, (m, a) -> m.mobilia() == Mobilia.CAIXAS_DE_ARQUIVO && m.variante() == 3 && a != Ambiente.GARAGEM);
		Set<Predio.Tipo> doCofre = Set.of(Predio.Tipo.BANCO, Predio.Tipo.TORRE, Predio.Tipo.LOJA, Predio.Tipo.CONVENIENCIA, Predio.Tipo.POSTO,
				Predio.Tipo.MERCADO);
		c(l, "cofre", doCofre, (m, a) -> m.mobilia() == Mobilia.COFRE_ARROMBADO && m.variante() == 0);
		c(l, "cofre_porta_arrancada", doCofre, (m, a) -> m.mobilia() == Mobilia.COFRE_ARROMBADO && m.variante() == 1);
		c(l, "cofre_virado", doCofre, (m, a) -> m.mobilia() == Mobilia.COFRE_ARROMBADO && m.variante() == 2);
		c(l, "cofre_sem_dial", doCofre, (m, a) -> m.mobilia() == Mobilia.COFRE_ARROMBADO && m.variante() == 3);
		c(l, "cofre_fechado", doCofre, (m, a) -> m.mobilia() == Mobilia.COFRE_ARROMBADO && m.variante() == 4);
		Set<Predio.Tipo> doForro = Set.of(Predio.Tipo.TORRE, Predio.Tipo.BANCO, Predio.Tipo.SHOPPING, Predio.Tipo.EDIFICIO);
		c(l, "forro", doForro, (m, a) -> m.mobilia() == Mobilia.FORRO_CAIDO);
		c(l, "forro_pendurado", doForro, (m, a) -> m.mobilia() == Mobilia.FORRO_PENDURADO);
		c(l, "computador", ESCRITORIOS, (m, a) -> m.mobilia() == Mobilia.COMPUTADOR_NO_CHAO && (m.variante() == 0 || m.variante() == 1));
		c(l, "computador_tela_estourada", ESCRITORIOS, (m, a) -> m.mobilia() == Mobilia.COMPUTADOR_NO_CHAO && m.variante() == 2);
		c(l, "computador_teclado", ESCRITORIOS, (m, a) -> m.mobilia() == Mobilia.COMPUTADOR_NO_CHAO && m.variante() >= 3);
		c(l, "computador_eletronicos", LOJAS, (m, a) -> m.mobilia() == Mobilia.COMPUTADOR_NO_CHAO && a == Ambiente.ELETRONICOS);
		// a casa e a garagem
		c(l, "gaveta", CASAS, (m, a) -> m.mobilia() == Mobilia.GAVETA_NO_CHAO && a == Ambiente.QUARTO);
		c(l, "gaveta_cozinha", CASAS, (m, a) -> m.mobilia() == Mobilia.GAVETA_NO_CHAO && a == Ambiente.COZINHA);
		c(l, "gaveta_de_aco", ESCRITORIOS, (m, a) -> m.mobilia() == Mobilia.GAVETA_NO_CHAO && m.variante() == 3);
		c(l, "cacos", CASAS, (m, a) -> m.mobilia() == Mobilia.CACOS_DE_LOUCA && a == Ambiente.COZINHA);
		c(l, "cacos_bar", loja, (m, a) -> m.mobilia() == Mobilia.CACOS_DE_LOUCA && a == Ambiente.BAR);
		Set<Predio.Tipo> casa = Set.of(Predio.Tipo.CASA);
		c(l, "garagem_latas", casa, (m, a) -> m.mobilia() == Mobilia.LATAS_DE_TINTA && a == Ambiente.GARAGEM);
		c(l, "garagem_caixas", casa, (m, a) -> m.mobilia() == Mobilia.CAIXAS_DE_ARQUIVO && a == Ambiente.GARAGEM);
		c(l, "garagem_carrinho_de_mao", casa, (m, a) -> m.mobilia() == Mobilia.CARRINHO_DE_MAO && a == Ambiente.GARAGEM);
		c(l, "garagem_material", casa, (m, a) -> m.mobilia() == Mobilia.MATERIAL_DE_OBRA && a == Ambiente.GARAGEM);
		c(l, "garagem_mancha", casa, (m, a) -> m.mobilia() == Mobilia.MANCHA_NA_BAIA && a == Ambiente.GARAGEM);
		// a praça, a escola, a igreja e a estação
		Set<Predio.Tipo> pracas = Set.of(Predio.Tipo.PRACA, Predio.Tipo.PARQUE, Predio.Tipo.ESCOLA);
		c(l, "pingue_pongue", pracas, (m, a) -> m.mobilia() == Mobilia.MESA_DE_PINGUE_PONGUE && !m.pes() && m.variante() <= 1);
		c(l, "pingue_pongue_rachada", pracas, (m, a) -> m.mobilia() == Mobilia.MESA_DE_PINGUE_PONGUE && !m.pes() && m.variante() == 2);
		c(l, "pingue_pongue_escola", Set.of(Predio.Tipo.ESCOLA), (m, a) -> m.mobilia() == Mobilia.MESA_DE_PINGUE_PONGUE && !m.pes());
		c(l, "pneus", pracas, (m, a) -> m.mobilia() == Mobilia.PNEU_PINTADO && m.variante() < 6);
		c(l, "pneus_minhoca", pracas, (m, a) -> m.mobilia() == Mobilia.PNEU_PINTADO && m.variante() >= 6 && m.variante() < 12);
		c(l, "pneu_arrancado", pracas, (m, a) -> m.mobilia() == Mobilia.PNEU_PINTADO && m.variante() >= 12);
		Set<Predio.Tipo> igreja = Set.of(Predio.Tipo.IGREJA);
		c(l, "confessionario", igreja, (m, a) -> m.mobilia() == Mobilia.CONFESSIONARIO && !m.pes() && m.variante() <= 1);
		c(l, "confessionario_rasgado", igreja, (m, a) -> m.mobilia() == Mobilia.CONFESSIONARIO && !m.pes() && (m.variante() == 2 || m.variante() == 3));
		c(l, "confessionario_tombado", igreja, (m, a) -> m.mobilia() == Mobilia.CONFESSIONARIO && !m.pes() && m.variante() == 6);
		c(l, "velario", igreja, (m, a) -> m.mobilia() == Mobilia.VELARIO && m.variante() <= 1);
		c(l, "velario_tombado", igreja, (m, a) -> m.mobilia() == Mobilia.VELARIO && m.variante() == 2);
		c(l, "velas_no_chao", igreja, (m, a) -> m.mobilia() == Mobilia.VELARIO && m.variante() == 3);
		c(l, "fuligem", igreja, (m, a) -> m.mobilia() == Mobilia.FULIGEM_NA_PAREDE);
		c(l, "skate_pista", Set.of(Predio.Tipo.PARQUE), (m, a) -> m.mobilia() == Mobilia.SKATE);
		c(l, "skate_quarto", CASAS, (m, a) -> m.mobilia() == Mobilia.SKATE && a == Ambiente.QUARTO);
		c(l, "balanca_estacao", Set.of(Predio.Tipo.ESTACAO), (m, a) -> m.mobilia() == Mobilia.BALANCA_DECIMAL);
		c(l, "balanca_plataforma", Set.of(Predio.Tipo.PLATAFORMA), (m, a) -> m.mobilia() == Mobilia.BALANCA_DECIMAL);
		c(l, "balanca_armazem", Set.of(Predio.Tipo.ARMAZEM), (m, a) -> m.mobilia() == Mobilia.BALANCA_DECIMAL);
		c(l, "bandejao_presidio", Set.of(Predio.Tipo.PRESIDIO), (m, a) -> m.mobilia() == Mobilia.CARRINHO_DE_ASSADEIRAS);
		// os cortes dentro dos prédios (o corte 1 a 4) e a cabine da polícia (o corte 11)
		c(l, "miudos_bar", loja, (m, a) -> (m.mobilia() == Mobilia.LATINHA && m.variante() < 6 || m.mobilia() == Mobilia.CASCO_DE_GARRAFA) && a == Ambiente.BAR);
		c(l, "miudos_sala", CASAS, (m, a) -> (m.mobilia() == Mobilia.GARRAFA_PET || m.mobilia() == Mobilia.JORNAL_NO_CHAO || m.mobilia() == Mobilia.OBJETO_PERDIDO
				|| m.mobilia() == Mobilia.GUARDA_CHUVA) && a == Ambiente.SALA);
		c(l, "copo_escritorio", ESCRITORIOS, (m, a) -> m.mobilia() == Mobilia.COPO_DESCARTAVEL && a == Ambiente.ESCRITORIO);
		c(l, "miudos_escola", Set.of(Predio.Tipo.ESCOLA), (m, a) -> (m.mobilia() == Mobilia.GARRAFA_PET || m.mobilia() == Mobilia.EMBALAGEM_DE_COMIDA)
				&& a == Ambiente.ESCOLA);
		c(l, "conserva", CASAS, (m, a) -> m.mobilia() == Mobilia.LATINHA && m.variante() >= 6);
		c(l, "porta_pallet_desabada", mercado, (m, a) -> m.mobilia() == Mobilia.PRATELEIRA_PORTA_PALLET && m.variante() >= 1 && m.variante() <= 5
				&& a == Ambiente.DEPOSITO);
		c(l, "torno_mecanica", Set.of(Predio.Tipo.OFICINA), (m, a) -> m.mobilia() == Mobilia.TORNO_MECANICO);
		c(l, "cabine", Set.of(Predio.Tipo.PRACA, Predio.Tipo.PARQUE), (m, a) -> a == Ambiente.BASE_COMUNITARIA);
		// a obra parada (a vala, o tapume) e os sacos junto da caçamba: os miúdos da rua (o Rua4D, pela conta)
		c(l, "obra_vala", Set.of(), null);
		c(l, "obra_tapume", Set.of(), null);
		c(l, "sacos_cacamba", Set.of(), null);
		c(l, "bota_fora", Set.of(), null);
		c(l, "ambulante_metro", Set.of(), null);
		// o lixo acumulado no térreo aberto (o corte 5: a conta do Mobiliar, fora do mobiliado)
		c(l, "lixo_terreo", Set.of(Predio.Tipo.TORRE, Predio.Tipo.SHOPPING), (m, a) -> m.mobilia() == Mobilia.LIXO_ACUMULADO);
		return l;
	}

	static List<String> todas() {
		return new ArrayList<>(COISAS.keySet());
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		var ir = Commands.literal("ir");
		for (String coisa : todas()) {
			ir.then(Commands.literal(coisa).then(Commands.argument("indice", IntegerArgumentType.integer(0, 500)).then(Commands.argument("vista",
					StringArgumentType.word()).then(Commands.argument("distancia", IntegerArgumentType.integer(0, 600)).then(Commands.argument("altura",
							IntegerArgumentType.integer(-20, 400)).executes(c -> ir(c, coisa)))))));
		}
		dispatcher.register(Commands.literal("dd").then(Commands.literal("decoracao4d").then(ir)
				.then(Commands.literal("contar").then(Commands.argument("raio", IntegerArgumentType.integer(64, 32000)).executes(IrNa4D::contar)))
				.then(Commands.literal("origem").then(Commands.argument("x", IntegerArgumentType.integer()).then(Commands.argument("z",
						IntegerArgumentType.integer()).executes(c -> {
							origem = new int[] {IntegerArgumentType.getInteger(c, "x"), IntegerArgumentType.getInteger(c, "z")};
							c.getSource().sendSuccess(() -> Component.literal("[dd] decoracao4d: a origem em " + origem[0] + ", " + origem[1]), false);
							return 1;
						})))).then(Commands.literal("vitrine").executes(VitrineDa4D::vitrine).then(Commands.literal("ver").then(Commands.argument("n",
								IntegerArgumentType.integer(0, 60)).then(Commands.argument("k", IntegerArgumentType.integer(0, 12)).executes(VitrineDa4D::ver)))))));
	}

	private static IrNaCampanha.Achado achado(double x, double y, double z, int rumo, String texto) {
		return new IrNaCampanha.Achado(new double[] {x + 0.5, y, z + 0.5}, IrNaRua3R.yawDoRumo(rumo), texto, 0);
	}

	/**
	 * O ambiente de cada móvel do prédio (pelo cômodo dele no Interiores.comodos): o do piso dele primeiro (o y igual), depois o de até 2
	 * abaixo (o do ar da 3D, a rede), e o pendurado no teto pelo y do bloco dele até o teto do cômodo (o andar de baixo não é o dele).
	 */
	private static Ambiente ambiente(Predio p, List<Comodos.Comodo> comodos, Interiores.Mobiliado mob, Interiores.Movel m) {
		int lx = m.x() - p.x0();
		int lz = m.z() - p.z0();
		for (int folga = 0; folga <= 2; folga++) {
			for (int k = 0; k < comodos.size() && k < mob.ambientes().size(); k++) {
				Comodos.Comodo c = comodos.get(k);
				int dy = m.y() - p.piso() - c.y;
				if (c.contem(lx, lz) && (dy == folga || folga == 2 && m.mobilia().noTeto() && dy > 2 && dy < c.teto[lz * c.largura + lx])) {
					return mob.ambientes().get(k);
				}
			}
		}
		return Ambiente.NENHUM;
	}

	/** As coisas de um prédio (o Mobiliado guardado do Mobiliar), cada uma no lugar dela. */
	static List<IrNaCampanha.Achado> noPredio(Rodovias r, Planta planta, Predio p, Coisa coisa, String onde) {
		List<IrNaCampanha.Achado> l = new ArrayList<>();
		Interiores.Mobiliado mob = Mobiliar.mobiliadoDoPredio(r, planta, p);
		if (coisa == COISAS.get("lixo_terreo")) {
			for (Interiores.Movel m : com.devilsden.decoracao.Rua4D.noTerreo(r, planta, p, mob)) {
				l.add(achado(m.x(), m.y(), m.z(), m.rumo(), "lixo_acumulado " + m.variante() + " (o térreo, " + onde + ")"));
			}
			return l;
		}
		Volume v = r.volume(p, planta.explosoes());
		List<Comodos.Comodo> comodos = Interiores.comodos(p, v);
		for (Interiores.Movel m : mob.moveis()) {
			Ambiente am = ambiente(p, comodos, mob, m);
			if (coisa.serve().test(m, am)) {
				// o de parede fica no bloco de cima do piso: a câmera olha para ele (o do teto, a coifa no alto da parede e o forro pendurado, já
				// tem o y do bloco dele no Movel: o Sala.noTeto e o naParedeAlta)
				int dy = m.mobilia().naParede() && !m.mobilia().noChaoNaVariante(m.variante()) ? 1 : 0;
				l.add(achado(m.x(), m.y() + dy, m.z(), m.rumo(), m.mobilia().id() + " " + m.variante() + " (" + am.name().toLowerCase(Locale.ROOT) + ", "
						+ onde + ")"));
			}
		}
		return l;
	}

	// ============================================================================================ a busca

	/** As coisas a até 'raio' de (px, pz), da mais perto para a mais longe (o lugar mais perto primeiro, até bastar). */
	static List<IrNaCampanha.Achado> achar(Rodovias r, String nome, int px, int pz, int raio, int bastam) {
		Coisa coisa = COISAS.get(nome);
		List<IrNaCampanha.Achado> saida = new ArrayList<>();
		if (nome.equals("ambulante_metro")) {
			// o ambulante na saída do metrô da praça (o corte 6: o Rua4D.ambulantes de cada metrópole com metrô, pela conta)
			for (Povoado no : r.povoados().nosPerto(px, pz, raio / Povoados.CELULA_VILA + 1)) {
				if (no.tipo() != Povoados.Tipo.METROPOLE || no.distancia(px, pz) > raio + no.raio()) {
					continue;
				}
				com.devilsden.ruinas.cidade.PlantaDoMetro metro = r.plantaDaMetropole(no).metro();
				if (metro == null) {
					continue;
				}
				List<IrNaCampanha.Achado> l = new ArrayList<>();
				for (com.devilsden.decoracao.Rua4D.NoAcesso m : com.devilsden.decoracao.Rua4D.ambulantes(metro, no.semente(), no.x() - no.raio() - 40,
						no.z() - no.raio() - 40, no.x() + no.raio() + 40, no.z() + no.raio() + 40)) {
					l.add(achado(m.x(), m.y(), m.z(), m.rumo(), "carrinho_ambulante " + m.variante() + " (o patamar de cima do acesso da praça, a metrópole "
							+ no.x() + ", " + no.z() + ")"));
				}
				saida.addAll(medir(l, px, pz, raio));
			}
			ordenar(saida);
			return saida;
		}
		if (coisa.serve() == null) {
			// os miúdos da rua (a obra parada e a caçamba: o Rua4D.miudos de cada cidade, pela conta)
			String de = nome.equals("obra_vala") ? "vala" : nome.equals("obra_tapume") ? "tapume" : nome.equals("bota_fora") ? "bota_fora" : "cacamba";
			for (Povoado no : r.povoados().nosPerto(px, pz, raio / Povoados.CELULA_VILA + 1)) {
				if ((no.tipo() != Povoados.Tipo.METROPOLE && no.tipo() != Povoados.Tipo.VILA) || no.distancia(px, pz) > raio + no.raio()) {
					continue;
				}
				List<IrNaCampanha.Achado> l = new ArrayList<>();
				for (com.devilsden.decoracao.Rua4D.Miudo m : com.devilsden.decoracao.Rua4D.miudos(r, no, no.x() - no.raio() - 40, no.z() - no.raio() - 40,
						no.x() + no.raio() + 40, no.z() + no.raio() + 40)) {
					if (m.de().equals(de)) {
						l.add(achado(m.x(), alturaDaRua(r, m), m.z(), m.rumo(), m.mobilia().id() + " " + m.variante() + " (" + de
								+ ", " + (no.tipo() == Povoados.Tipo.METROPOLE ? "a metrópole " : "a vila ") + no.x() + ", " + no.z() + ")"));
					}
				}
				saida.addAll(medir(l, px, pz, raio));
			}
			ordenar(saida);
			return saida;
		}
		if (coisa.tipos().contains(Predio.Tipo.PRESIDIO)) {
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
		if (coisa.tipos().contains(Predio.Tipo.ESTACAO) || coisa.tipos().contains(Predio.Tipo.PLATAFORMA)) {
			for (PlantaDaEstacao e : r.estacoesPerto(px - raio, pz - raio, px + raio, pz + raio, 0)) {
				for (Predio p : e.predios()) {
					if (coisa.tipos().contains(p.tipo())) {
						saida.addAll(medir(noPredio(r, e, p, coisa, "a estação da vila " + e.estacao().vila().x() + ", " + e.estacao().vila().z()), px, pz,
								raio));
					}
				}
			}
			ordenar(saida);
			return saida;
		}
		if (coisa.tipos().contains(Predio.Tipo.ARMAZEM)) {
			for (PlantaDoTerminal t : r.terminaisPerto(px - raio, pz - raio, px + raio, pz + raio, 0)) {
				for (Predio p : t.predios()) {
					if (p.tipo() == Predio.Tipo.ARMAZEM) {
						saida.addAll(medir(noPredio(r, t, p, coisa, "o terminal de " + t.terminal().metropole().x() + ", " + t.terminal().metropole().z()),
								px, pz, raio));
					}
				}
			}
			ordenar(saida);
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
			String nomeDaCidade = (c.tipo() == Povoados.Tipo.METROPOLE ? "a metrópole " : "a vila ") + c.x() + ", " + c.z();
			Planta planta = c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c) : r.planta(c);
			List<IrNaCampanha.Achado> l = new ArrayList<>();
			for (Predio p : planta.predios()) {
				if (coisa.tipos().contains(p.tipo())) {
					l.addAll(noPredio(r, planta, p, coisa, p.tipo().name().toLowerCase(Locale.ROOT) + ", " + nomeDaCidade));
				}
			}
			saida.addAll(medir(l, px, pz, raio));
			ordenar(saida);
		}
		return saida;
	}

	/** O y do miúdo da rua (o do lote no tapume; a calçada pela greide da rua mais perto, aproximado: a câmera se ajusta). */
	private static double alturaDaRua(Rodovias r, com.devilsden.decoracao.Rua4D.Miudo m) {
		if (m.y() > Integer.MIN_VALUE + 1) {
			return m.y();
		}
		for (com.devilsden.ruinas.povoado.Povoados.Trecho t : r.trechosPerto(m.x() - 3, m.z() - 3, m.x() + 3, m.z() + 3)) {
			com.devilsden.ruinas.estrada.Leito l = com.devilsden.ruinas.estrada.Leito.em(List.of(t), m.x(), m.z());
			if (l != null) {
				return Math.floor(r.greide().altura(l.rua(), Math.max(0, Math.min(l.rua().comprimento(), l.estacao())))) + 1;
			}
		}
		return 64;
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

	/** As coisas que vão longe (o presídio, a estação, o armazém, os raros). */
	static boolean longe(String nome) {
		Set<Predio.Tipo> t = COISAS.get(nome).tipos();
		return t.isEmpty() || t.contains(Predio.Tipo.PRESIDIO) || nome.equals("torno_mecanica") || nome.equals("porta_pallet_desabada") || nome.equals("cabine") || t.contains(Predio.Tipo.ESTACAO) || t.contains(Predio.Tipo.PLATAFORMA) || t.contains(Predio.Tipo.ARMAZEM)
				|| nome.startsWith("cofre_") || nome.startsWith("moenda") || nome.equals("fila_tombada") || nome.startsWith("trilho")
				|| nome.equals("ganchos_no_chao") || nome.startsWith("coifa") || nome.startsWith("expositor_") || nome.startsWith("assadeiras_")
				|| nome.startsWith("confessionario_") || nome.equals("skate_pista") || nome.equals("latas_obra");
	}

	/** A busca que alarga até achar o INDICE-ésimo (o que o comando e o teste usam). */
	static List<IrNaCampanha.Achado> nasBuscas(Rodovias r, String coisa, int px, int pz, int indice) {
		List<IrNaCampanha.Achado> achados = List.of();
		for (int raio : longe(coisa) ? ALCANCES_LONGE : ALCANCES) {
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
			String falha = "[dd] decoracao4d: só há " + achados.size() + " (" + coisa + ")";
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
		// a câmera anda na altura do piso debaixo do alvo (o de parede e o do alto ficam acima dele) e olha para o alvo (a passada de juiz de
		// 13/11/2026: com a câmera na altura do de parede, a cabeça batia no teto e a foto saía colada na parede)
		double baseY = ALTOS.contains(coisa) ? alvoY - 2 : pisoDebaixo(level, a.ponto());
		double t = livre(level, a.ponto(), para, vista.equals("cima"), distancia, altura, baseY);
		if (!vista.equals("cima") && t < distancia - 0.3) {
			for (int k = 0; k < 8; k++) {
				double ang = Math.PI / 4 * k;
				double[] p = {f[0] * Math.cos(ang) + d[0] * Math.sin(ang), f[1] * Math.cos(ang) + d[1] * Math.sin(ang)};
				double tp = livre(level, a.ponto(), p, false, distancia, altura, baseY);
				if (tp > t + 0.4) {
					t = tp;
					para = p;
				}
			}
		}
		// a câmera não para dentro de um móvel (ela passa por eles no caminho, mas a foto de dentro do modelo só mostra o lado de dentro dele:
		// o banco da igreja na rodada d3-4d_h): recua para o alvo até ficar no ar
		while (!vista.equals("cima") && t > 1.0 && dentroDeMovel(level, a.ponto(), para, t, baseY + altura * Math.min(1, t / Math.max(1, distancia)))) {
			t -= 0.2;
		}
		double camX = a.ponto()[0] + para[0] * (vista.equals("cima") ? 0 : t);
		double camZ = a.ponto()[2] + para[1] * (vista.equals("cima") ? 0 : t);
		double camY = vista.equals("cima") ? baseY + t : baseY + altura * Math.min(1, t / Math.max(1, distancia));
		double horizontal = Math.hypot(a.ponto()[0] - camX, a.ponto()[2] - camZ);
		float pitch = vista.equals("cima") ? 89.9F : (float) Math.toDegrees(Math.atan2(camY + 1.62 - alvoY, Math.max(0.01, horizontal)));
		float yaw = vista.equals("cima") ? a.rumo() : (float) Math.toDegrees(Math.atan2(-(a.ponto()[0] - camX), a.ponto()[2] - camZ));
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(level, camX, camY, camZ, yaw, pitch);
		String texto = String.format(Locale.ROOT, "[dd] decoracao4d (%s) %d: %s; em (%.1f, %.1f, %.1f), %.0f blocos da origem", coisa, indice, a.texto(),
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
		// a câmera passa pelos móveis da decoração e para em todo o resto (a parede, o teto, o telhado de escada e de laje, o vidro: a passada
		// de juiz de 13/11/2026; nos cômodos apertados a gôndola e o balcão a deixavam colada no alvo, e só o bloco cheio deixava a câmera
		// entrar no telhado da igreja)
		net.minecraft.world.level.block.state.BlockState b = level.getBlockState(net.minecraft.core.BlockPos.containing(x, y, z));
		return !b.isAir() && !(b.getBlock() instanceof com.devilsden.decoracao.bloco.BlocoMovel);
	}

	/** A câmera em (ponto + para·t, y) tem um móvel nos pés, no corpo ou nos olhos? */
	private static boolean dentroDeMovel(ServerLevel level, double[] ponto, double[] para, double t, double y) {
		double x = ponto[0] + para[0] * t;
		double z = ponto[2] + para[1] * t;
		for (double dy : new double[] {0, 1.0, 1.62}) {
			if (level.getBlockState(net.minecraft.core.BlockPos.containing(x, y + dy, z)).getBlock() instanceof com.devilsden.decoracao.bloco.BlocoMovel) {
				return true;
			}
		}
		return false;
	}

	/** O y da câmera no piso debaixo do ponto (desce pelo ar e pelos móveis da decoração, até 3), mais 0,4. */
	private static double pisoDebaixo(ServerLevel level, double[] ponto) {
		int x = (int) Math.floor(ponto[0]);
		int z = (int) Math.floor(ponto[2]);
		int y = (int) Math.floor(ponto[1]);
		for (int k = 0; k < 3; k++) {
			net.minecraft.world.level.block.state.BlockState b = level.getBlockState(new net.minecraft.core.BlockPos(x, y - 1, z));
			if (!b.isAir() && !(b.getBlock() instanceof com.devilsden.decoracao.bloco.BlocoMovel)) {
				break;
			}
			y--;
		}
		return y + 0.4;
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
		String texto = String.format(Locale.ROOT, "[dd] decoracao4d a até %d de (%d, %d): %s; as mais perto %s", raio, o[0], o[1], n, maisPerto);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
