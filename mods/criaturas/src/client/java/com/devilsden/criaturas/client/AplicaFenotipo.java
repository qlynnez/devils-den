package com.devilsden.criaturas.client;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;

/**
 * A CHAMADA DO FENÓTIPO no desenho (o contrato da V0 com a V2, pacote 2; a família V-c, o arquivo da V2): liga, desliga, move e escala as
 * partes do modelo pelo genoma da criatura (as famílias de partes, a forma, as marcas da volta mudada: o toco, o broto, a crosta).
 * <p>
 * VAZIA na V0. O {@code ModeloDaCriatura.setupAnim} a chama a cada quadro, DEPOIS do {@code resetPose} de todas as partes e ANTES do
 * {@link AnimadorDaCriatura}. As partes se acham pelo nome do contrato ({@code ModeloDaCriatura.parte(Ossos.CABECA)}); o genoma pela
 * criatura ({@code criatura.genoma()}, {@code criatura.marcas()}, {@code criatura.volta()}). O {@code visible} não volta sozinho no
 * {@code resetPose}: quem esconde, mostra.
 */
public final class AplicaFenotipo {
	private AplicaFenotipo() {
	}

	public static void aplicar(ModeloDaCriatura modelo, CriaturaDoVirus criatura) {
	}
}
