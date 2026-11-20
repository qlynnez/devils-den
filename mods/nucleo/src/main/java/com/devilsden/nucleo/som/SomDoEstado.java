package com.devilsden.nucleo.som;

import java.util.List;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * O MATERIAL NO ESTADO (a Alpha jogável, a S0, o pacote 2, 20/11/2026; a família N-som): o bloco cujo material muda com uma propriedade
 * inteira do estado (o tapume de compensado ou de zinco, a escada prolongável de alumínio ou de madeira, o fardo de papelão, de PET, de lata,
 * de filme ou de sucata, a tampa de bueiro de ferro, de grelha ou de concreto, o pilarete de aço ou o frade de concreto, a tabela de basquete,
 * o calço de roda). Um material por valor, de 0 ao máximo; o SoundType sai do {@link SonsDosMateriais#tipo}. O bloco o usa no
 * {@code getSoundType(BlockState)} (BlockBehaviour: o som pode mudar por estado).
 * <p>
 * A tabela de cada um é a do lab/materiais_da_decoracao.py (a tabela FORA, a origem "estado"); o teste de lá lê o {@code SomDoEstado.de(...)}
 * do Java e confere valor a valor.
 */
public final class SomDoEstado {
	private final IntegerProperty propriedade;
	private final Material[] materiais;

	private SomDoEstado(IntegerProperty propriedade, Material[] materiais) {
		this.propriedade = propriedade;
		this.materiais = materiais;
	}

	/**
	 * O material de cada valor da propriedade, de 0 ao máximo, nesta ordem. Recusa a lista que não cobre os valores (a propriedade que não
	 * começa no 0, o valor sem material ou o material a mais).
	 */
	public static SomDoEstado de(IntegerProperty propriedade, Material... porValor) {
		int menor = Integer.MAX_VALUE;
		int maior = Integer.MIN_VALUE;
		for (int v : propriedade.getPossibleValues()) {
			menor = Math.min(menor, v);
			maior = Math.max(maior, v);
		}
		if (menor != 0 || porValor.length != maior + 1) {
			throw new IllegalArgumentException("o som do estado " + propriedade.getName() + " (de " + menor + " a " + maior + ") com "
					+ porValor.length + " materiais: um por valor, de 0 ao máximo");
		}
		for (Material m : porValor) {
			if (m == null) {
				throw new IllegalArgumentException("o som do estado " + propriedade.getName() + " com um valor sem material");
			}
		}
		return new SomDoEstado(propriedade, porValor.clone());
	}

	/** O material do estado (o valor da propriedade). */
	public Material material(BlockState estado) {
		return this.materiais[estado.getValue(this.propriedade)];
	}

	/** O SoundType do estado (o do material). */
	public SoundType tipo(BlockState estado) {
		return SonsDosMateriais.tipo(this.material(estado));
	}

	/** A propriedade que diz o material. */
	public IntegerProperty propriedade() {
		return this.propriedade;
	}

	/** Os materiais, um por valor, de 0 ao máximo. */
	public List<Material> materiais() {
		return List.of(this.materiais);
	}
}
