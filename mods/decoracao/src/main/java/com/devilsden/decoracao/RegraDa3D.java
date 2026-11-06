package com.devilsden.decoracao;

import java.util.function.Supplier;

import com.devilsden.ruinas.cidade.RegraDaParte3;
import com.devilsden.ruinas.cidade.Varandas3D;

/**
 * A REGRA DE ANTES da frente 3D da decoração parte 3 (a onda 3, 05/11/2026; o molde é a RegraDa2A e a RegraDa3I), só para as provas das
 * digitais: dentro do naRegraDeAntes, a decoração sai como no main de antes da 3D (2abd32d7, com a onda 2, a 3O, a 3R, a 3C, o conserto das
 * respostas e a 3I): a loja sem as caras novas (a padaria, o açougue, o material de construção), o mercado sem os cantos, o quarto sem a cara
 * de criança, a cozinha sem o armário aéreo, a casa sem o quintal, a varanda e a laje, o esqueleto e o muro sem ambiente (a OBRA e os
 * RESTOS), a escola sem o ao ar (a base 5), a praça sem o parquinho quebrado, o comércio ambulante e as estantes do coreto, o banco sem as
 * cédulas, nenhum dos blocos novos da 3D, a cama de solteiro, o balanço, o escorregador e a gangorra só com o desenho de antes. A varanda
 * larga da casa (o gancho da 3D nas Ruínas, Varandas3D) também fica de fora. No mundo sem a parte 3 (o RegraDaParte3.antes das Ruínas), a
 * 3D também fica de fora: ela é da parte 3. No jogo, nunca.
 */
public final class RegraDa3D {
	private static final ThreadLocal<Boolean> ANTES = ThreadLocal.withInitial(() -> false);

	private RegraDa3D() {
	}

	/** A conta feita na regra de antes da 3D, a da decoração e a da varanda larga das Ruínas (as contas guardadas têm de ser feitas de novo). */
	public static <T> T naRegraDeAntes(Supplier<T> conta) {
		boolean antes = ANTES.get();
		ANTES.set(true);
		try {
			return Varandas3D.naRegraDeAntes(conta);
		} finally {
			ANTES.set(antes);
		}
	}

	/** A 3D vale nesta conta: nem a regra de antes dela, nem o mundo sem a parte 3. */
	public static boolean ativa() {
		return !ANTES.get() && !RegraDaParte3.antes();
	}
}
