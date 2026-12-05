package com.devilsden.criaturas.novas.dragao;

/**
 * As metas do dragão deformado (a especificação 08, 2.1; a frente {@code novo-dragao}, 04/12/2026), no molde das 4 do phantom:
 * <ul>
 * <li>o alvo (1): {@link MetaDoAlvoDoDragao};</li>
 * <li>a estratégia (1), o mergulho (2) e o círculo, com a subida (3): {@link MetaDaEstrategia}, {@link MetaDoMergulho},
 * {@link MetaDoCirculo}.</li>
 * </ul>
 */
public final class MetasDoDragao {
	private MetasDoDragao() {
	}

	public static void registrar(DragaoDeformado dragao) {
		dragao.metas().addGoal(1, new MetaDaEstrategia(dragao));
		dragao.metas().addGoal(2, new MetaDoMergulho(dragao));
		dragao.metas().addGoal(3, new MetaDoCirculo(dragao));
		dragao.metasDoAlvo().addGoal(1, new MetaDoAlvoDoDragao(dragao));
	}
}
