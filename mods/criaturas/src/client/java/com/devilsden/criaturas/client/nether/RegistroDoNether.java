package com.devilsden.criaturas.client.nether;

import com.devilsden.criaturas.client.nether.ghast.RegistroDoGhast;
import com.devilsden.criaturas.client.nether.hoglin.RegistroDoHoglin;
import com.devilsden.criaturas.client.nether.piglin.RegistroDoPiglin;
import com.devilsden.criaturas.client.nether.wither.RegistroDoWither;

/**
 * O REGISTRO DOS DESENHOS NOSSOS dos mobs do Nether (a retexturização, 03/12/2026; a especificação 06, seção 2.5). Cada criatura tem o seu
 * registro, num arquivo só dela: a base preenche o piglin e deixa os outros 3 VAZIOS, para as frentes tex-ghast, tex-hoglin e tex-wither
 * trabalharem em paralelo sem conflito (cada uma só mexe no próprio {@code Registro...}).
 */
public final class RegistroDoNether {
	private RegistroDoNether() {
	}

	public static void registrar() {
		registrarPiglin();
		registrarGhast();
		registrarHoglin();
		registrarWither();
	}

	static void registrarPiglin() {
		RegistroDoPiglin.registrar();
	}

	static void registrarGhast() {
		RegistroDoGhast.registrar();
	}

	static void registrarHoglin() {
		RegistroDoHoglin.registrar();
	}

	static void registrarWither() {
		RegistroDoWither.registrar();
	}
}
