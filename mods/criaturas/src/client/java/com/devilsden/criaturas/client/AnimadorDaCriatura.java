package com.devilsden.criaturas.client;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;

/**
 * A CHAMADA DO ANIMADOR no desenho (o contrato da V0 com a V3; a família V-c, o arquivo da V3): o rastejar procedural (os apoios do trailer,
 * ligados ao passo), as ações em JSON (sair da terra, o enterrar, o bote, o giro, o recuar da luz, o atordoado, o levantar) e as poses.
 * <p>
 * VAZIA na V0 (o corpo provisório fica na pose de rastejar do arquivo, parado). O {@code ModeloDaCriatura.setupAnim} a chama a cada quadro,
 * depois do {@link AplicaFenotipo}. O que ela lê: a fase ({@code criatura.fase()}: a ATORDOADA, o LEVANTANDO, o EMERGINDO, o ENTERRANDO), a
 * pose do jogo ({@code EMERGING}, {@code DIGGING}), as marcas e o último evento ({@code criatura.ultimoEvento()},
 * {@code criatura.tiqueDoUltimoEvento()}: o bote, o grito, o giro, o levantar).
 */
public final class AnimadorDaCriatura {
	private AnimadorDaCriatura() {
	}

	/**
	 * @param passo       o {@code limbSwing} (a distância andada)
	 * @param quantoPasso o {@code limbSwingAmount} (de 0 a 1)
	 * @param idade       os tiques de vida com a fração do quadro
	 * @param cabecaYaw   o giro da cabeça em relação ao corpo (graus)
	 * @param cabecaPitch o olhar para cima e para baixo (graus)
	 */
	public static void animar(ModeloDaCriatura modelo, CriaturaDoVirus criatura, float passo, float quantoPasso, float idade, float cabecaYaw,
			float cabecaPitch) {
	}
}
