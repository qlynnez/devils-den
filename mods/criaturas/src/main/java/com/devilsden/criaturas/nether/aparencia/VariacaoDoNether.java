package com.devilsden.criaturas.nether.aparencia;

import java.util.UUID;

/**
 * A VARIAÇÃO PELO UUID dos mobs do Nether (a retexturização, 03/12/2026; a especificação 06, seção 5). A conta pura: o mesmo UUID dá a
 * mesma resposta no servidor, em todos os clientes e depois de salvar e carregar, sem nada novo na rede nem no save (o UUID chega ao cliente
 * no {@code ClientboundAddEntityPacket}). Cada traço tem o seu SAL ({@code "piglin/presas"}...), e a mistura do SplitMix64 deixa os traços
 * independentes entre si.
 * <p>
 * ⚑ Mudar esta conta muda a cara de todos os mobs dos saves do dono: o {@code VariacaoDoNetherTest} guarda os valores de 5 UUIDs fixos e
 * avisa.
 */
public final class VariacaoDoNether {
	private static final long PHI = 0x9E3779B97F4A7C15L;

	private VariacaoDoNether() {
	}

	/** O finalizador do SplitMix64. */
	static long finalizar(long z) {
		z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
		z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
		return z ^ (z >>> 31);
	}

	/** A mistura do UUID com o sal do traço. */
	public static long mistura(UUID uuid, String sal) {
		long base = uuid.getMostSignificantBits() ^ Long.rotateLeft(uuid.getLeastSignificantBits(), 29) ^ (sal.hashCode() * PHI);
		return finalizar(finalizar(base) + PHI);
	}

	/** Um número em [0, 1) do traço. */
	public static double unidade(UUID uuid, String sal) {
		return (mistura(uuid, sal) >>> 11) * 0x1.0p-53;
	}

	/** Um índice em [0, n). */
	public static int indice(UUID uuid, String sal, int n) {
		return (int) Math.floorMod(mistura(uuid, sal), (long) n);
	}

	/** O traço ligado com a chance p. */
	public static boolean chance(UUID uuid, String sal, double p) {
		return unidade(uuid, sal) < p;
	}

	/** Um número em [min, max). */
	public static float faixa(UUID uuid, String sal, float min, float max) {
		return (float) (min + (max - min) * unidade(uuid, sal));
	}
}
