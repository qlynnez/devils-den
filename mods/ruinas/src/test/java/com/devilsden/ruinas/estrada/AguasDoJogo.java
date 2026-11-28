package com.devilsden.ruinas.estrada;

import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.BiPredicate;

import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.terra.agua.AguasDoMundo;
import com.devilsden.terra.agua.Lagoas;
import com.devilsden.terra.agua.Mar;
import com.devilsden.terra.agua.Rios;
import com.devilsden.terra.vulcao.Vulcoes;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.levelgen.WorldgenRandom;

/**
 * AS ÁGUAS DO JOGO REFEITAS NO TESTE (a B4 da rota nova, 28/11/2026): o Mar, as Lagoas e os Rios de uma semente sem o jogo, no molde do
 * QuedasDoMundoTest.salDoJogo. O jogo faz (o RandomState do 1.20.1, sem o legacy_random_source) cada ruído com o NormalNoise.create de um
 * gerador fromHashOf(nome do ruído) da fábrica posicional da semente; aqui, o mesmo pelo normalNoise do QuedasDoMundoTest (os PerlinNoise do
 * jogo, sem o Bootstrap). As funções do roteador:
 * <ul>
 * <li>a continentalidade e a estranheza são o shifted_noise do jogo: o ruído em (x × xz_scale + desloc_x, 0, z × xz_scale + desloc_z),
 * com desloc_x = offset(x / 4, 0, z / 4) × 4 (o shift_a) e desloc_z = offset(z / 4, x / 4, 0) × 4 (o shift_b);</li>
 * <li>a máscara dos rios é o ruído devilsden_terra:rios em (x, 0, z).</li>
 * </ul>
 * Os números dos ruídos do jogo vêm do arquivo que o lab/gera_terra.py tira do jar (mods/terra/src/test/resources/ruidos-do-jogo.json); o
 * dos rios, do noise/rios.json do mod Terra (o mesmo que o jogo carrega). As provas de que a conta é a do jogo, no AguasNoMundoTest: o
 * aContaEADoJogo (a continentalidade e a estranheza nos 409 pontos do /dd biomas da rodada ANTES) e o aMascaraEAsLagoasSaoAsDoJogo (a
 * máscara dos rios, a continentalidade e os picos e vales nos 458 pontos do /dd aguas perfis do DEPOIS, e as lagoas, o mar e os povoados
 * no mar do censo do /dd aguas mapa do CONTROLE).
 */
public final class AguasDoJogo {
	static final Path TERRA = Path.of("../terra/src");
	static final Path PARAMETROS = TERRA.resolve("test/resources/ruidos-do-jogo.json");
	static final Path WORLDGEN = TERRA.resolve("main/resources/data/devilsden_terra/worldgen");

	/** A continentalidade, a estranheza e a máscara crua de uma semente, e o sal dos vulcões dela. */
	public record Ruidos(Mar.Continentalidade continentalidade, Rios.Ruido estranheza, Rios.Ruido mascara, long salDosVulcoes) {
		/** As três contas do mundo da semente, com o mar no 'limite' (o AguasDoMundo.novas do jogo, sem o jogo). */
		public AguasDoMundo.Aguas aguas(double limite) {
			Mar mar = new Mar(this.continentalidade, limite);
			return new AguasDoMundo.Aguas(mar, new Lagoas(this.salDosVulcoes, mar), new Rios(this.estranheza, this.mascara, mar, this.salDosVulcoes));
		}
	}

	private AguasDoJogo() {
	}

	public static Ruidos daSemente(long semente) throws IOException {
		JsonObject p = ler(PARAMETROS);
		JsonObject terreno = ler(WORLDGEN.resolve("noise_settings/ermo.json"));
		WorldgenRandom.Algorithm algoritmo = terreno.get("legacy_random_source").getAsBoolean() ? WorldgenRandom.Algorithm.LEGACY
				: WorldgenRandom.Algorithm.XOROSHIRO;
		PositionalRandomFactory fabrica = algoritmo.newInstance(semente).forkPositional();
		JsonObject ruidos = p.getAsJsonObject("ruidos");
		Vulcoes.Ruido deslocamento = ruido(fabrica, p.get("deslocamento").getAsString(), ruidos);
		Rios.Ruido continentalidade = deslocada(fabrica, p.getAsJsonObject("continentalidade"), ruidos, deslocamento);
		Rios.Ruido estranheza = deslocada(fabrica, p.getAsJsonObject("estranheza"), ruidos, deslocamento);
		JsonObject rios = ler(WORLDGEN.resolve("noise/rios.json"));
		Vulcoes.Ruido mascara = QuedasDoMundoTest.normalNoise(fabrica.fromHashOf(new ResourceLocation("devilsden_terra", "rios")),
				rios.get("firstOctave").getAsInt(), amplitudes(rios));
		return new Ruidos(continentalidade::em, estranheza, (x, z) -> mascara.em(x, 0, z), QuedasDoMundoTest.salDoJogo(semente));
	}

	/** O shifted_noise do jogo (o continents e o ridges do overworld). */
	private static Rios.Ruido deslocada(PositionalRandomFactory fabrica, JsonObject funcao, JsonObject ruidos, Vulcoes.Ruido deslocamento) {
		Vulcoes.Ruido r = ruido(fabrica, funcao.get("ruido").getAsString(), ruidos);
		double escala = funcao.get("xz_scale").getAsDouble();
		return (x, z) -> {
			double dx = deslocamento.em(x * 0.25, 0.0, z * 0.25) * 4.0;
			double dz = deslocamento.em(z * 0.25, x * 0.25, 0.0) * 4.0;
			return r.em(x * escala + dx, 0.0, z * escala + dz);
		};
	}

	private static Vulcoes.Ruido ruido(PositionalRandomFactory fabrica, String nome, JsonObject ruidos) {
		JsonObject r = ruidos.getAsJsonObject(nome);
		return QuedasDoMundoTest.normalNoise(fabrica.fromHashOf(new ResourceLocation(nome)), r.get("firstOctave").getAsInt(), amplitudes(r));
	}

	private static double[] amplitudes(JsonObject r) {
		JsonArray a = r.getAsJsonArray("amplitudes");
		double[] amplitudes = new double[a.size()];
		for (int i = 0; i < amplitudes.length; i++) {
			amplitudes[i] = a.get(i).getAsDouble();
		}
		return amplitudes;
	}

	private static JsonObject ler(Path arquivo) throws IOException {
		return JsonParser.parseString(Files.readString(arquivo, StandardCharsets.UTF_8)).getAsJsonObject();
	}

	/**
	 * Os povoados do mundo da semente pela MESMA ENTRADA DO JOGO (o SalDosPovoados): o Povoados.doJogo, se ele existir no ramo (a J2, os
	 * discos 30% maiores na área, com os mesmos centros), senão o construtor de hoje. Assim o mundo da J2 entra sozinho na junção. O sal é o
	 * do SalDosPovoados (o sal dos vulcões com o número próprio dos povoados).
	 */
	public static Povoados povoadosDoJogo(long salDosVulcoes) {
		long sal = Povoados.mistura(salDosVulcoes ^ 0x50F0AD05_C1DADE5L);
		BiPredicate<Integer, Integer> vulcoes = (x, z) -> Vulcoes.naRegiao(salDosVulcoes, x, z);
		try {
			Method doJogo = Povoados.class.getMethod("doJogo", long.class, BiPredicate.class);
			return (Povoados) doJogo.invoke(null, sal, vulcoes);
		} catch (NoSuchMethodException e) {
			return new Povoados(sal, vulcoes);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("o Povoados.doJogo falhou", e);
		}
	}

	/** O mapa de quem: "o do jogo (Povoados.doJogo, a J2)" ou "o de hoje (o construtor do SalDosPovoados)". */
	public static String qualMapa() {
		try {
			Povoados.class.getMethod("doJogo", long.class, BiPredicate.class);
			return "o do jogo (o Povoados.doJogo, a J2)";
		} catch (NoSuchMethodException e) {
			return "o de hoje (o construtor do SalDosPovoados)";
		}
	}
}
