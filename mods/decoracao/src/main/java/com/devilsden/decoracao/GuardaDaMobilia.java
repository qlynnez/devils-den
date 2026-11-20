package com.devilsden.decoracao;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * A GUARDA DE CADA MÓVEL (a Alpha jogável, a R-A2, 19/11/2026; o plano da Alpha, 2.2 e 4.1, a família D-gu): o JEITO de guardar (nada; o
 * GUARDADO, com a ficha e o número de lugares; o VASCULHAR; a CAMA) e o PAPEL (o que ele guarda: a comida, a roupa, a arma, o geral, o
 * remédio). Sem o jogo: só o Mobilia.
 * <p>
 * <b>Hoje</b> (o comportamento de antes da R-A2): os 19 GUARDADOS de antes ({@link Mobilia#naListaDosGuardados}: os 14 da 3ª leva e os 5 das
 * frentes 2S, 3D, 4A, 4S e 4D), todos com {@link #LUGARES_DE_HOJE} lugares; o resto NADA. O papel dos 19 é o da pesquisa do loot
 * (docs/design/estudos/alpha-jogavel/pesquisa-loot.md, §4.6, PROPOSTA): ninguém o lê ainda.
 * <p>
 * <b>O contrato.</b> Quem MUDA os valores é só a L1 (os novos guardados com o tamanho, o vasculhar, as camas, os papéis), no bloco marcado do
 * {@code static} abaixo. Quem lê:
 * <ul>
 * <li>o registro (BlocosDaDecoracao): a classe do bloco (o GUARDADO tem a ficha; o de dois blocos também) e os blocos do tipo da ficha;</li>
 * <li>a ficha (bloco/GuardadoBlockEntity): o tamanho, no getContainerSize e no load;</li>
 * <li>o uso (bloco/UsoDaMobilia): o clique do VASCULHAR e da CAMA;</li>
 * <li>o {@link Mobilia#guardado()}, que segue esta tabela;</li>
 * <li>a L1 no loot: o papel.</li>
 * </ul>
 * ⚠ O jeito e o papel novos vão NO FIM dos enums. ⚠ O tamanho diferente de 27 pede o menu do tamanho (a L1, no GuardadoBlockEntity.createMenu):
 * o ChestMenu.threeRows de hoje recusa o contêiner menor que 27 (o checkContainerSize). ⚠ A ficha é criada no registro, no início do mod: a
 * tabela não muda com o jogo rodando.
 */
public final class GuardaDaMobilia {
	/** O jeito de guardar. ⚠ O novo vai no fim. */
	public enum Jeito {
		/** Não guarda nada (o padrão). */
		NADA,
		/** Guarda: o bloco tem a ficha (o GuardadoBlockEntity) com os lugares, e abre na tela. */
		GUARDADO,
		/** Vasculha: o clique solta o que achar uma vez (a L1, pelo Vasculhar da L0); o bloco não tem ficha. */
		VASCULHAR,
		/** A cama: o clique marca o renascer (a L1); nunca dorme. O bloco não tem ficha. */
		CAMA
	}

	/** O papel: o que o móvel guarda (a tabela do loot é papel × nível do lugar, a L0 e a L1). ⚠ O novo vai no fim. */
	public enum Papel {
		COMIDA, ROUPA, ARMA, GERAL, REMEDIO
	}

	/**
	 * A guarda de um móvel: o jeito, os lugares (só o GUARDADO tem, de 1 a 54, o maior menu de baú do jogo; os outros, 0) e o papel.
	 */
	public record Guarda(Jeito jeito, int lugares, Papel papel) {
		public Guarda {
			Objects.requireNonNull(jeito, "o jeito");
			Objects.requireNonNull(papel, "o papel");
			if (jeito == Jeito.GUARDADO ? lugares < 1 || lugares > 54 : lugares != 0) {
				throw new IllegalArgumentException("os lugares do " + jeito + ": " + lugares + " (o GUARDADO de 1 a 54; os outros, 0)");
			}
		}

		/** O bloco tem a ficha (o inventário)? Só o GUARDADO. */
		public boolean temFicha() {
			return this.jeito == Jeito.GUARDADO;
		}
	}

	/** Os lugares de todo guardado de hoje (a tela do baú, de 3 fileiras: GuardadoBlockEntity.java:29 e :73-74 até a R-A2). */
	public static final int LUGARES_DE_HOJE = 27;

	private static final Guarda NADA = new Guarda(Jeito.NADA, 0, Papel.GERAL);
	private static final Map<Mobilia, Guarda> TABELA = new EnumMap<>(Mobilia.class);

	static {
		// 1. o de antes: os 19 da lista dos guardados, com 27 lugares (o papel GERAL até o 2); o resto NADA
		for (Mobilia m : Mobilia.values()) {
			TABELA.put(m, m.naListaDosGuardados() ? new Guarda(Jeito.GUARDADO, LUGARES_DE_HOJE, Papel.GERAL) : NADA);
		}
		// 2. o papel dos 19 (a pesquisa do loot, §4.6, PROPOSTA); os do GERAL: o gaveteiro, o criado-mudo, o arquivo de aço, o baú de
		// brinquedos, a bancada de ferramentas e o tambor
		papel(Papel.COMIDA, Mobilia.GELADEIRA, Mobilia.ARMARIO_DE_COZINHA, Mobilia.GELADEIRA_DE_BEBIDAS);
		papel(Papel.ROUPA, Mobilia.GUARDA_ROUPA, Mobilia.ARMARIO_DE_ACO, Mobilia.ARMARIO_DE_BOMBEIRO, Mobilia.BAU_DE_PE_DE_CAMA,
				Mobilia.GUARDA_VOLUMES);
		papel(Papel.ARMA, Mobilia.ARMARIO_DE_ARMAS, Mobilia.COFRE_ARROMBADO);
		papel(Papel.REMEDIO, Mobilia.ARMARIO_DE_REMEDIOS, Mobilia.CARRINHO_DE_EMERGENCIA, Mobilia.GELADEIRA_DE_VACINAS);
		// 3. ---- a L1: os novos guardados (com o tamanho), o vasculhar, as camas e os papéis, daqui para baixo (por(m, jeito, lugares, papel)) ----
	}

	private GuardaDaMobilia() {
	}

	/** Muda o papel dos móveis (o jeito e os lugares ficam). */
	private static void papel(Papel papel, Mobilia... moveis) {
		for (Mobilia m : moveis) {
			Guarda g = TABELA.get(m);
			TABELA.put(m, new Guarda(g.jeito(), g.lugares(), papel));
		}
	}

	/** Põe a guarda do móvel (a L1, no bloco 3 do static). */
	@SuppressWarnings("unused")
	private static void por(Mobilia m, Jeito jeito, int lugares, Papel papel) {
		TABELA.put(m, new Guarda(jeito, lugares, papel));
	}

	/** A guarda do móvel. */
	public static Guarda de(Mobilia m) {
		return TABELA.get(m);
	}

	/** O jeito de guardar do móvel. */
	public static Jeito jeito(Mobilia m) {
		return TABELA.get(m).jeito();
	}

	/** O bloco do móvel tem a ficha (o inventário)? Só o GUARDADO. */
	public static boolean temFicha(Mobilia m) {
		return TABELA.get(m).temFicha();
	}

	/** Os lugares da ficha do móvel (0 no que não tem ficha). */
	public static int lugares(Mobilia m) {
		return TABELA.get(m).lugares();
	}

	/** O papel do móvel (o que ele guarda). */
	public static Papel papel(Mobilia m) {
		return TABELA.get(m).papel();
	}
}
