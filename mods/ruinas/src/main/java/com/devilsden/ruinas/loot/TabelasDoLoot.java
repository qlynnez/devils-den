package com.devilsden.ruinas.loot;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import com.devilsden.ruinas.DevilsDenRuinas;
import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.Predio;

import net.minecraft.resources.ResourceLocation;

/**
 * OS IDS DAS TABELAS DO LOOT DA ALPHA (a frente L0, 19/11/2026; a lista em docs/design/estudos/alpha-jogavel/lista-l0.md). O contrato entre o
 * gerador (lab/gera_loot.py, que escreve os arquivos em data/devilsden_ruinas/loot_tables/) e quem grava um id no mundo: a Construcao (os 14
 * de hoje), a decoração (a L1: o papel × o nível, o cofre fechado), o Carros (a L2: os veículos, a carga) e os vasculháveis (a L1, a L2 e a
 * L3). Ninguém escreve um id à mão: chama esta classe. O LootTest confere que todo id daqui tem o arquivo e que todo arquivo é um id daqui.
 * <p>
 * O "menor" de cada id é o menor contêiner (em lugares) que pode receber a tabela sem perder pilha (o jogo joga fora o que não cabe, com o
 * aviso "Tried to over-fill a container", LootTable.java:141-145): 5 nos guardados e nos veículos (o menor guardado e o porta-luvas), 3 no
 * vasculhar (o Vasculhar solta no máximo 3 pilhas), 9 na carga.
 */
public final class TabelasDoLoot {
	/** O papel do móvel: o que ele guarda. */
	public enum Papel {
		COMIDA, ROUPA, ARMA, GERAL, REMEDIO;

		public String nome() {
			return this.name().toLowerCase(Locale.ROOT);
		}
	}

	/** O nível do lugar: T0 a casa; T1 o comércio e o serviço; T2 a saúde e o resgate; T3 a delegacia, o presídio e a polícia; T4 a base. */
	public enum Nivel {
		T0, T1, T2, T3, T4;

		public String nome() {
			return this.name().toLowerCase(Locale.ROOT);
		}
	}

	/** O compartimento ou o tipo de veículo (a L2 escolhe pelo tipo e pelo lado do clique; a lista-l0.md, 2.4). */
	public enum Veiculo {
		CABINE, PORTAMALAS, CACAMBA, BAGAGEIRO, COZINHA_DE_BORDO, VIATURA, CARRO_FORTE, AMBULANCIA, BOMBEIRO, MILITAR, BAULETO, ENTREGA;

		public ResourceLocation tabela() {
			return id("veiculos/" + this.name().toLowerCase(Locale.ROOT));
		}
	}

	/**
	 * As pastas de data/devilsden_ruinas/loot_tables/ que são do loot da Alpha (o lab/gera_loot.py apaga e escreve só estas). A blocks/ (o drop
	 * dos blocos das Ruínas) é dos geradores de cada frente e nunca é do loot.
	 */
	public static final List<String> PASTAS = List.of("chests", "vasculhar", "veiculos", "carga");

	public static final int MENOR_DO_GUARDADO = 5;
	public static final int MENOR_DO_VASCULHAR = Vasculhar.MAXIMO_DE_PILHAS;
	public static final int MENOR_DA_CARGA = 9;

	/** As 14 categorias de hoje (Arquiteto.categoriaDoLoot): a Construcao grava chests/CATEGORIA; o mesmo id de antes da Alpha. */
	public static final List<String> CATEGORIAS = List.of("bombeiros", "casa", "delegacia", "entulho", "escola", "escritorio", "farmacia",
			"galpao", "igreja", "mercado", "obra", "posto", "presidio", "shopping");
	/** O cofre FECHADO (1 em 10 cofres): o raro, com a espada de fogo. */
	public static final ResourceLocation COFRE_FECHADO = id("chests/cofre_fechado");
	/** As lixeiras CHEIAS e a caçamba de lixo: a comida estragada, rara. */
	public static final ResourceLocation LIXO = id("vasculhar/lixo");
	/** A caçamba de entulho: quase sempre nada. */
	public static final ResourceLocation ENTULHO = id("vasculhar/entulho");
	/** A carga de um tipo só (o caminhão-baú, o contêiner, o vagão fechado): sorteia uma das sub-tabelas carga/so_*. */
	public static final ResourceLocation CARGA = id("carga/mercadoria");
	/** As sub-tabelas da carga (só a CARGA as chama; ninguém as grava). */
	public static final List<String> SUBTABELAS_DA_CARGA = List.of("pao", "batata", "cenoura", "maca", "alga", "biscoito", "couro", "podre");

	private static final Map<ResourceLocation, Integer> TODAS;

	static {
		Map<ResourceLocation, Integer> todas = new LinkedHashMap<>();
		for (String categoria : CATEGORIAS) {
			todas.put(doPredio(categoria), MENOR_DO_GUARDADO);
		}
		for (Papel papel : Papel.values()) {
			for (Nivel nivel : Nivel.values()) {
				todas.put(doMovel(papel, nivel), MENOR_DO_GUARDADO);
			}
		}
		todas.put(COFRE_FECHADO, MENOR_DO_GUARDADO);
		for (Papel papel : Papel.values()) {
			todas.put(vasculhar(papel), MENOR_DO_VASCULHAR);
		}
		todas.put(LIXO, MENOR_DO_VASCULHAR);
		todas.put(ENTULHO, MENOR_DO_VASCULHAR);
		for (Veiculo v : Veiculo.values()) {
			todas.put(v.tabela(), MENOR_DO_GUARDADO);
		}
		todas.put(CARGA, MENOR_DA_CARGA);
		for (String sub : SUBTABELAS_DA_CARGA) {
			todas.put(id("carga/so_" + sub), MENOR_DA_CARGA);
		}
		TODAS = Collections.unmodifiableMap(todas);
	}

	private TabelasDoLoot() {
	}

	/** A tabela de um dos 14 de hoje: chests/CATEGORIA (a Construcao a grava no baú do prédio). */
	public static ResourceLocation doPredio(String categoria) {
		return id("chests/" + categoria);
	}

	/** A tabela do prédio pelo tipo (a categoria do Arquiteto), ou null para quem não guarda (a praça, o parque). */
	@Nullable
	public static ResourceLocation doPredio(Predio.Tipo tipo) {
		String categoria = Arquiteto.categoriaDoLoot(tipo);
		return categoria == null ? null : doPredio(categoria);
	}

	/** A tabela do móvel pelo papel e pelo nível do lugar: chests/PAPEL_NIVEL (a L1 a grava no guardado). */
	public static ResourceLocation doMovel(Papel papel, Nivel nivel) {
		return id("chests/" + papel.nome() + "_" + nivel.nome());
	}

	/** A tabela do vasculhar pelo papel, sem nível (o bloco sem ficha não sabe o nível do lugar no clique). */
	public static ResourceLocation vasculhar(Papel papel) {
		return id("vasculhar/" + papel.nome());
	}

	/**
	 * O nível de um dos 14 de hoje (a L1 lê o id que o baú da Construcao trouxe e troca pelo do papel do móvel no mesmo nível); null se a
	 * categoria não é uma das 14. A T4 (a base) não vem da Construcao: é de quem sabe que está na base.
	 */
	@Nullable
	public static Nivel nivel(String categoria) {
		return switch (categoria) {
			case "casa", "obra", "entulho" -> Nivel.T0;
			case "escritorio", "mercado", "posto", "escola", "shopping", "igreja", "galpao" -> Nivel.T1;
			case "farmacia", "bombeiros" -> Nivel.T2;
			case "delegacia", "presidio" -> Nivel.T3;
			default -> null;
		};
	}

	/** O nível do id gravado por um dos 14 (devilsden_ruinas:chests/CATEGORIA), ou null se o id não é um deles. */
	@Nullable
	public static Nivel nivel(@Nullable ResourceLocation tabelaDoPredio) {
		if (tabelaDoPredio == null || !tabelaDoPredio.getNamespace().equals(DevilsDenRuinas.MOD_ID)
				|| !tabelaDoPredio.getPath().startsWith("chests/")) {
			return null;
		}
		String categoria = tabelaDoPredio.getPath().substring("chests/".length());
		return CATEGORIAS.contains(categoria) ? nivel(categoria) : null;
	}

	/** Todos os ids, cada um com o menor contêiner que pode recebê-lo, na ordem da lista. */
	public static Map<ResourceLocation, Integer> todas() {
		return TODAS;
	}

	/** O menor contêiner do id (0 se o id não é do loot da Alpha). */
	public static int menor(ResourceLocation tabela) {
		return TODAS.getOrDefault(tabela, 0);
	}

	private static ResourceLocation id(String caminho) {
		return new ResourceLocation(DevilsDenRuinas.MOD_ID, caminho);
	}
}
