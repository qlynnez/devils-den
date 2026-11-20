package com.devilsden.decoracao;

import java.util.EnumMap;
import java.util.Map;

import com.devilsden.nucleo.som.Material;

/**
 * O MATERIAL DE CADA MÓVEL, para o som (a Alpha jogável, a R-A2, 19/11/2026; o plano da Alpha, 2.3 e 4.1, a família D-ma): o material de cada
 * móvel e de cada variante desenhada. Sem o jogo: só o Mobilia e o Material do núcleo. O som sai do material pelo núcleo
 * (SonsDosMateriais.tipo): o registro (BlocosDaDecoracao) põe o da variante 0 no Properties.sound(...), e o BlocoMovel.getSoundType dá o de
 * cada estado (pela variante do estado).
 * <p>
 * <b>Hoje</b> é a regra de antes ({@link #deHoje}): o móvel de madeira (Mobilia.madeira) é {@link Material#MADEIRA}, o resto
 * {@link Material#METAL_AGUDO}. Com o SonsDosMateriais de hoje (a MADEIRA soa WOOD, o resto METAL), o som de cada bloco é o mesmo de antes da
 * R-A2 (o WOOD e o METAL pela madeira, BlocosDaDecoracao.java:38-40).
 * <p>
 * <b>O contrato.</b> Quem ESCREVE é só a S0, pelo gerador (lab/materiais_da_decoracao.py, a família L-ma), nas duas tabelas abaixo (a do
 * móvel e a das variantes); quem não está nelas fica com a regra de hoje. Quem lê: o registro e o BlocoMovel (a R-A2); a escuta e os passos
 * da criatura (a V4 e a V6), pelo {@link #material(Mobilia, int)}. A ferramenta, a dureza e a cor do mapa NÃO saem daqui: seguem no
 * Mobilia.madeira() (a tag do machado do lab/gera_decoracao.py; o BlocosDaDecoracaoTest confere).
 */
public final class MateriaisDaMobilia {
	/** O material do móvel inteiro (todas as variantes), quando não é o da regra de hoje. ⚑ Só a S0 escreve (o gerador). */
	private static final Map<Mobilia, Material> DO_MOVEL = new EnumMap<>(Mobilia.class);
	/**
	 * O material de cada variante, quando a variante muda o material (o índice é a variante; o null e a variante além do fim caem no do
	 * móvel). ⚑ Só a S0 escreve (o gerador).
	 */
	private static final Map<Mobilia, Material[]> DAS_VARIANTES = new EnumMap<>(Mobilia.class);

	static {
		// ---- a tabela gerada pela S0 (o lab/materiais_da_decoracao.py), daqui para baixo; hoje, vazia ----
	}

	private MateriaisDaMobilia() {
	}

	/** O material do móvel (o da variante 0: o do item, o do criativo e o do Properties do registro). */
	public static Material material(Mobilia m) {
		return material(m, 0);
	}

	/** O material da variante desenhada do móvel (a variante 0 no móvel sem variante). */
	public static Material material(Mobilia m, int variante) {
		Material[] dasVariantes = DAS_VARIANTES.get(m);
		if (dasVariantes != null && variante >= 0 && variante < dasVariantes.length && dasVariantes[variante] != null) {
			return dasVariantes[variante];
		}
		Material doMovel = DO_MOVEL.get(m);
		return doMovel != null ? doMovel : deHoje(m);
	}

	/** A regra de hoje (a de antes da R-A2): o móvel de madeira é MADEIRA; o resto, METAL_AGUDO (o METAL do jogo). */
	public static Material deHoje(Mobilia m) {
		return m.madeira() ? Material.MADEIRA : Material.METAL_AGUDO;
	}
}
