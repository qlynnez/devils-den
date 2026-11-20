package com.devilsden.criaturas.corpo;

import com.devilsden.criaturas.genoma.Genoma;

import net.minecraft.nbt.CompoundTag;

/**
 * A CHAMADA DA MONTAGEM DO FENÓTIPO na árvore do indivíduo (o contrato da V1, pacote 2, com a V2, pacote 2, 20/11/2026; a família V-c, o
 * ARQUIVO DA V2, como o {@code AplicaFenotipo}): o fenótipo ({@code Fenotipo.de(genoma, volta)}) vira a árvore da criatura.
 * <p>
 * VAZIA na V1. A {@link Montagem} a chama UMA vez por árvore (a semente e a volta: o cliente guarda a árvore), depois da forma assada e antes
 * do fecho (o nível de detalhe e as faces de dentro, que valem também para o que ela puser). O que ela tem, no {@link Montagem.Rascunho}:
 * <ul>
 * <li>{@code ajustar(osso, Montagem.Ajuste)}: o {@code Fenotipo.Ajuste} campo a campo (os graus de base e os px no pivô vão para o PartPose:
 * o resetPose volta a eles; a escala dos CUBOS em volta do pivô, nunca a do osso; o escondido; o "sem cubos");</li>
 * <li>{@code tirar(nome)}: a cadeia do braço do trailer que não serve sai (o {@code doTrailer} falso, o toco, o broto; o {@code semBraco()}),
 * e os nomes ficam livres para a cadeia nova com os MESMOS nomes ({@code braco_<encaixe>_<n>}, {@code mao_<encaixe>}: a V3 os acha);</li>
 * <li>{@code porCaixa(...)} e {@code porPeca(...)}: os braços além dos 6 do trailer (os 12 encaixes), os segmentos e a mão, e as partes das
 * famílias ({@code Fenotipo.FAMILIAS}), por criatura; {@code superficie(osso, aoLongo, emVolta)} e {@code Montagem.grausParaNormal} levam o
 * lugar e o giro do fenótipo para a caixa do osso.</li>
 * </ul>
 * O quadro (o que muda com o tempo: o broto que cresce na noite, a crosta que racha) fica no {@code AplicaFenotipo}. O teste
 * {@code MontagemDoFenotipoTest} monta 2.000 fenótipos de verdade com estas chamadas (as caixas no lugar das peças das famílias, que ainda
 * não existem): o exemplo para a V2.
 */
public final class MontagemDoFenotipo {
	private MontagemDoFenotipo() {
	}

	/**
	 * @param arvore o rascunho da árvore do indivíduo (o corpo do trailer na forma do genoma)
	 * @param genoma o genoma da criatura
	 * @param volta  a volta mudada (uma cópia)
	 */
	public static void montar(Montagem.Rascunho arvore, Genoma genoma, CompoundTag volta) {
	}
}
