package com.devilsden.terra.agua;

import java.util.Map;
import java.util.WeakHashMap;

import com.devilsden.terra.DevilsDenTerra;
import com.devilsden.terra.vulcao.SalDosVulcoes;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

/**
 * AS ÁGUAS SECAS DE UM MUNDO (a B4 da rota nova, 28/11/2026): o Mar, as Lagoas e os Rios com os números do jogo, um objeto por mundo.
 * <ul>
 * <li>a continentalidade e a estranheza vêm do AMOSTRADOR DO CLIMA do mundo (o RandomState.sampler(), o mesmo que o Rodovias.de já usa
 * para o piso, Rodovias.java:243-247): as funções do roteador sem os guardados (flat_cache e cache_2d), contadas no ponto pedido, com y 0
 * (a continentalidade e a estranheza do jogo não olham o y);</li>
 * <li>a máscara dos rios vem do ruído devilsden_terra:rios do mundo (o noise/rios.json), no NormalNoise.getValue(x, 0, z);</li>
 * <li>o sal das lagoas sai do sal dos vulcões (SalDosVulcoes).</li>
 * </ul>
 * Tudo pura conta (nenhum chunk gerado), de qualquer thread. Os testes refazem os mesmos números sem o jogo (o AguasDoJogo das Ruínas,
 * conferido com o jogo: a continentalidade e a estranheza pelo CSV do /dd biomas; a máscara, as lagoas e o mar pelo /dd aguas perfis e
 * pelo /dd aguas mapa). Hoje só o dev lê (o /dd aguas): o mundo fica igual.
 */
public final class AguasDoMundo {
	/** O ruído da máscara dos rios (lab/gera_terra.py). */
	public static final ResourceKey<NormalNoise.NoiseParameters> RUIDO_DOS_RIOS = ResourceKey.create(Registries.NOISE, DevilsDenTerra.id("rios"));

	/** As três contas de um mundo. */
	public record Aguas(Mar mar, Lagoas lagoas, Rios rios) {
		/** As mesmas águas com outro limite do mar (as fotos da P21): as lagoas e os rios da costa mudam junto. */
		public Aguas comLimite(double limite) {
			Mar outro = this.mar.comLimite(limite);
			return new Aguas(outro, this.lagoas.comMar(outro), this.rios.comMar(outro));
		}
	}

	private static final Map<ServerLevel, Aguas> POR_MUNDO = new WeakHashMap<>();

	private AguasDoMundo() {
	}

	public static synchronized Aguas de(ServerLevel level) {
		return POR_MUNDO.computeIfAbsent(level, AguasDoMundo::novas);
	}

	private static Aguas novas(ServerLevel level) {
		RandomState estado = level.getChunkSource().randomState();
		Climate.Sampler amostrador = estado.sampler();
		DensityFunction continentalidade = amostrador.continentalness();
		DensityFunction estranheza = amostrador.weirdness();
		NormalNoise mascara = estado.getOrCreateNoise(RUIDO_DOS_RIOS);
		long salDosVulcoes = SalDosVulcoes.de(level);
		Mar mar = new Mar((x, z) -> continentalidade.compute(new DensityFunction.SinglePointContext(x, 0, z)));
		Rios rios = new Rios((x, z) -> estranheza.compute(new DensityFunction.SinglePointContext(x, 0, z)),
				(x, z) -> mascara.getValue(x, 0, z), mar, salDosVulcoes);
		return new Aguas(mar, new Lagoas(salDosVulcoes, mar), rios);
	}
}
