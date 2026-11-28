package com.devilsden.terra.agua;

import java.util.List;

/**
 * O MAR SECO (a B4 da rota nova, 28/11/2026; o pedido do dono de 14/11/2026: "onde havia oceano fica o fundo do oceano"): onde a
 * continentalidade do jogo fica abaixo do LIMITE. É só a MÁSCARA: a B4 diz onde o mar fica e mais nada. O fundo cavado é da 10.1 (o relevo
 * das águas), e o mar no 'proibido' dos povoados do mundo novo é da 8.1b. Água nenhuma: o mar é seco (o nível do mar fica em −64, o fluido
 * padrão é o ar e não há aquífero; ninguém aqui lê o nível do mar).
 * <p>
 * A continentalidade se lê no CANTO DO QUARTO (x & ~3, z & ~3): é onde o jogo a lê para o bioma (o Climate.Sampler pelo QuartPos) e para o
 * relevo (o flat_cache do NoiseChunk guarda os cantos dos quartos e interpola a célula de 4 × 8 × 4). No jogo, ela vem do amostrador do
 * clima do mundo (AguasDoMundo, o mesmo amostrador que o Rodovias já tem); nos testes, do ruído refeito pelo PerlinNoise do jogo (o
 * AguasDoJogo das Ruínas, conferido com o CSV do /dd biomas). As duas são a mesma conta.
 * <p>
 * Hoje ninguém lê o mar: o mundo de hoje fica igual. Os planejadores novos (a megalópole, os parques, a usina) o leem desde o 1º dia.
 */
public final class Mar {
	/** A continentalidade do jogo em (x, z): o Mar já chama no canto do quarto. */
	@FunctionalInterface
	public interface Continentalidade {
		double em(int x, int z);
	}

	/**
	 * ⚑ P21, o limite (o padrão do plano até o dono escolher pelas fotos do mapa da B4): −0,19, a borda do oceano do jogo. As faixas da
	 * continentalidade do jogo (a Minecraft Wiki, "World generation"): o oceano fundo de −1,05 a −0,455, o oceano de −0,455 a −0,19, a costa de
	 * −0,19 a −0,11 e o interior próximo de −0,11 a 0,03. Abaixo do limite, o mar; a faixa da costa fica em terra (a praia de cascalho do
	 * Leito Seco de hoje, que vai até o LIMITE_LEITO, −0,046, do lab/gera_terra.py). O escolhido fica aqui, travado pelo AguasTest.
	 */
	public static final double LIMITE = -0.19;
	/** Os limites das fotos do mapa para a P21: mais mar (a costa do jogo inteira no mar), o padrão e menos mar (a plataforma em terra). */
	public static final List<Double> LIMITES_DAS_FOTOS = List.of(-0.11, -0.19, -0.30);

	private final Continentalidade continentalidade;
	private final double limite;

	public Mar(Continentalidade continentalidade, double limite) {
		this.continentalidade = continentalidade;
		this.limite = limite;
	}

	/** O mar com o LIMITE. */
	public Mar(Continentalidade continentalidade) {
		this(continentalidade, LIMITE);
	}

	/** O mesmo mar com outro limite (as fotos da P21). */
	public Mar comLimite(double outro) {
		return new Mar(this.continentalidade, outro);
	}

	public double limite() {
		return this.limite;
	}

	/** A continentalidade do jogo no canto do quarto de (x, z). */
	public double continentalidade(int x, int z) {
		return this.continentalidade.em(x & ~3, z & ~3);
	}

	/** (x, z) está no mar? */
	public boolean noMar(int x, int z) {
		return this.continentalidade(x, z) < this.limite;
	}
}
