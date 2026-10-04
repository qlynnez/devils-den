package com.devilsden.ruinas.estrada;

import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.TagsRuinas;
import com.devilsden.terra.BlocosTerra;

import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * Do que a estrada é feita em cada bioma (pedido do dono, 04/10/2026: "variar o tipo de bloco
 * conforme o bioma"). O bioma vem das tags piso_* (TagsRuinas).
 *
 * - asfalto: o da pista; a 'alternativa' entra em manchas (a parte 'chanceAlternativa' que sobra);
 * - acostamento: a faixa de 1 bloco ao lado da pista (não há calçada);
 * - aterro: o que enche por baixo quando a pista passa acima do chão;
 * - talude: a rampa dos lados (do aterro e do corte);
 * - cobertura: o que cobre a pista nos pedaços tomados pelo bioma (areia no deserto…);
 * - monte: o que se amontoa em cima da cobertura mais grossa (null: nada);
 * - buraco: o que fica no fundo do buraco do asfalto (o ar deixa o buraco aberto);
 * - estilos: o peso de cada estilo de prédio das vilas e ruínas do bioma (M3b), na ordem de
 *   Predio.Estilo: reboco, tijolo, concreto, madeira. Proposta do agente: o deserto pinta de reboco,
 *   o ermo é de concreto, a floresta tem mais madeira.
 */
enum Piso {
	ARENOSO(BlocosRuinas.ASFALTO_ARENOSO, BlocosRuinas.ASFALTO_RACHADO, 0.7, BlocosTerra.AREIA_QUEIMADA, BlocosTerra.AREIA_QUEIMADA,
			BlocosTerra.AREIA_QUEIMADA, BlocosTerra.AREIA_QUEIMADA, BlocosTerra.AREIA_QUEIMADA, BlocosTerra.AREIA_QUEIMADA,
			new double[] {50, 15, 30, 5}),
	EMPOEIRADO(BlocosRuinas.ASFALTO_EMPOEIRADO, BlocosRuinas.ASFALTO_RACHADO, 0.7, Blocks.GRAVEL, BlocosTerra.ROCHA_DESTRUIDA,
			Blocks.GRAVEL, Blocks.GRAVEL, Blocks.COBBLESTONE, Blocks.AIR, new double[] {25, 25, 45, 5}),
	DE_LAMA(BlocosRuinas.ASFALTO_RACHADO, BlocosRuinas.ASFALTO, 0.55, Blocks.PACKED_MUD, Blocks.PACKED_MUD,
			Blocks.PACKED_MUD, Blocks.PACKED_MUD, null, Blocks.AIR, new double[] {35, 35, 20, 10}),
	DE_TERRA(BlocosRuinas.ASFALTO_RACHADO, BlocosRuinas.ASFALTO, 0.55, Blocks.COARSE_DIRT, Blocks.DIRT,
			Blocks.COARSE_DIRT, Blocks.COARSE_DIRT, Blocks.DEAD_BUSH, Blocks.AIR, new double[] {20, 30, 15, 35}),
	COMUM(BlocosRuinas.ASFALTO_RACHADO, BlocosRuinas.ASFALTO, 0.6, Blocks.GRAVEL, Blocks.DIRT,
			Blocks.GRAVEL, Blocks.GRAVEL, null, Blocks.AIR, new double[] {25, 25, 25, 25});

	final Block asfalto;
	final Block alternativa;
	final double chanceAsfalto;
	final Block acostamento;
	final Block aterro;
	final Block talude;
	final Block cobertura;
	final Block monte;
	final Block buraco;
	final double[] estilos;

	Piso(Block asfalto, Block alternativa, double chanceAsfalto, Block acostamento, Block aterro, Block talude, Block cobertura,
			Block monte, Block buraco, double[] estilos) {
		this.asfalto = asfalto;
		this.alternativa = alternativa;
		this.chanceAsfalto = chanceAsfalto;
		this.acostamento = acostamento;
		this.aterro = aterro;
		this.talude = talude;
		this.cobertura = cobertura;
		this.monte = monte;
		this.buraco = buraco;
		this.estilos = estilos;
	}

	static Piso de(Holder<Biome> bioma) {
		if (bioma.is(TagsRuinas.PISO_ARENOSO)) {
			return ARENOSO;
		}
		if (bioma.is(TagsRuinas.PISO_EMPOEIRADO)) {
			return EMPOEIRADO;
		}
		if (bioma.is(TagsRuinas.PISO_DE_LAMA)) {
			return DE_LAMA;
		}
		if (bioma.is(TagsRuinas.PISO_DE_TERRA)) {
			return DE_TERRA;
		}
		return COMUM;
	}
}
