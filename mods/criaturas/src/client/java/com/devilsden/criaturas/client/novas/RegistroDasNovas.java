package com.devilsden.criaturas.client.novas;

import com.devilsden.criaturas.client.novas.anjo.RegistroDoAnjo;
import com.devilsden.criaturas.client.novas.dragao.RegistroDoDragao;
import com.devilsden.criaturas.client.novas.gargula.RegistroDaGargula;

/**
 * O REGISTRO DOS DESENHOS das criaturas novas (04/12/2026; a especificação 08, seção 8.1). Cada criatura tem o seu registro, num arquivo só
 * dela: a base os deixa com o {@code NoopRenderer} do jogo (sem renderizador registrado, o cliente quebra ao desenhar a entidade), e as
 * frentes {@code novo-dragao}, {@code novo-gargula} e {@code novo-anjo} trocam cada um pelo renderizador nosso, sem conflito.
 */
public final class RegistroDasNovas {
	private RegistroDasNovas() {
	}

	public static void registrar() {
		RegistroDoDragao.registrar();
		RegistroDaGargula.registrar();
		RegistroDoAnjo.registrar();
	}
}
