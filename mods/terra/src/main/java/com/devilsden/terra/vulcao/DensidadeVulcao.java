package com.devilsden.terra.vulcao;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.levelgen.DensityFunction;

/**
 * A função de densidade "devilsden_terra:vulcao": leva os vulcões (Vulcoes) para dentro do terreno
 * do jogo. Os JSON de data/devilsden_terra/worldgen/density_function/vulcao/ a usam de dois jeitos:
 * - "regiao": 1 dentro da região vulcânica, 0 fora. O roteador troca a temperatura por 1,5 onde
 *   dá 1, e só o bioma vulcânico aceita temperatura acima de 1,2 (lab/gera_terra.py).
 * - "altura": quanto o cone levanta o chão, em unidades do "offset" do jogo (128 blocos por
 *   unidade). Somada ao offset, sobe o terreno de verdade: cavernas e regras de superfície valem
 *   no vulcão como no resto do mundo.
 *
 * O "noise" do JSON só serve para chegar à semente do mundo (SalDosVulcoes). Quando o terreno liga
 * os ruídos à semente (mapAll), esta função calcula o sal uma vez e o guarda.
 */
public record DensidadeVulcao(DensityFunction.NoiseHolder ruido, Saida saida, long sal) implements DensityFunction.SimpleFunction {
	/** Um bloco de altura, em unidades de offset: o gradiente vertical do jogo cai 3 em 384 blocos. */
	static final double OFFSET_POR_BLOCO = 1.0 / 128.0;

	private static final MapCodec<DensidadeVulcao> DADOS = RecordCodecBuilder.mapCodec(dados -> dados.group(
			DensityFunction.NoiseHolder.CODEC.fieldOf("noise").forGetter(DensidadeVulcao::ruido),
			Saida.CODEC.fieldOf("saida").forGetter(DensidadeVulcao::saida)
	).apply(dados, (ruido, saida) -> new DensidadeVulcao(ruido, saida, 0L)));
	public static final KeyDispatchDataCodec<DensidadeVulcao> CODEC = KeyDispatchDataCodec.of(DADOS);

	public enum Saida implements StringRepresentable {
		REGIAO("regiao"),
		ALTURA("altura");

		static final StringRepresentable.EnumCodec<Saida> CODEC = StringRepresentable.fromEnum(Saida::values);
		private final String nome;

		Saida(String nome) {
			this.nome = nome;
		}

		@Override
		public String getSerializedName() {
			return this.nome;
		}
	}

	@Override
	public double compute(DensityFunction.FunctionContext ponto) {
		return switch (this.saida) {
			case REGIAO -> Vulcoes.naRegiao(this.sal, ponto.blockX(), ponto.blockZ()) ? 1.0 : 0.0;
			case ALTURA -> Vulcoes.alturaDoCone(this.sal, ponto.blockX(), ponto.blockZ()) * OFFSET_POR_BLOCO;
		};
	}

	@Override
	public DensityFunction mapAll(DensityFunction.Visitor visitante) {
		DensityFunction.NoiseHolder ligado = visitante.visitNoise(this.ruido);
		long novoSal = ligado.noise() == null ? 0L : SalDosVulcoes.de(ligado.noise());
		return visitante.apply(new DensidadeVulcao(ligado, this.saida, novoSal));
	}

	@Override
	public double minValue() {
		return 0.0;
	}

	@Override
	public double maxValue() {
		return this.saida == Saida.REGIAO ? 1.0 : Vulcoes.ALTURA * OFFSET_POR_BLOCO;
	}

	@Override
	public KeyDispatchDataCodec<? extends DensityFunction> codec() {
		return CODEC;
	}
}
