package com.devilsden.criaturas.client;

import java.nio.file.Files;
import java.util.Arrays;
import java.util.Locale;

import com.devilsden.criaturas.DevilsDenCriaturas;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;

/**
 * A MEDIDA DO CUSTO DO DESENHO das criaturas (a V1, pacote 2, 20/11/2026; a lista da V1, V1.29): o tempo do quadro inteiro (de um fim do
 * desenho do mundo ao outro, o {@code WorldRenderEvents.END}) e, dentro dele, o tempo e os vértices do desenho das criaturas, por janela de
 * {@link #JANELA_S} s, numa linha do log ({@code [devilsden_criaturas] a medida do desenho ...}).
 * <p>
 * DESLIGADA no jogo de verdade: só liga com o arquivo {@value #MARCA} na pasta do jogo (a {@code run} do cliente de teste), conferido a cada
 * leitura da biblioteca (o começo e o F3+T). A rodada de medida o cria antes de abrir o jogo e o apaga depois. Ligada, ela custa duas leituras
 * do relógio por criatura desenhada. O número que vale é o desta linha com a máquina sozinha (a trava {@code maquina-sozinha}).
 */
public final class MedidorDoDesenho {
	/** O arquivo que liga a medida (na pasta do jogo). */
	public static final String MARCA = "devilsden_medir_criaturas";
	public static final int JANELA_S = 10;
	private static boolean ligado;
	private static boolean registrado;

	private static long ultimoFim;
	private static long inicioDaJanela;
	private static float[] quadros = new float[4096];
	private static int nQuadros;
	// o quadro da vez
	private static int criaturas;
	private static long nanos;
	private static long vertices;
	private static final int[] NIVEIS = new int[3];
	// a janela
	private static long somaCriaturas;
	private static long somaNanos;
	private static long somaVertices;
	private static final long[] SOMA_NIVEIS = new long[3];
	/** Os mobs do Nether desenhados pelos renderizadores NOSSOS, por tipo, na janela: {quantos, nanos, vértices}. */
	private static final java.util.Map<net.minecraft.world.entity.EntityType<?>, long[]> NETHER = new java.util.LinkedHashMap<>();

	private MedidorDoDesenho() {
	}

	/** Ligada? (pública desde a retexturização, 03/12/2026: os renderizadores do {@code client.nether} a leem.) */
	public static boolean ligado() {
		return ligado;
	}

	/** Confere o arquivo da marca (na leitura da biblioteca) e registra o fim do quadro uma vez. */
	static void reler() {
		Minecraft mc = Minecraft.getInstance();
		boolean antes = ligado;
		ligado = mc != null && mc.gameDirectory != null && Files.exists(mc.gameDirectory.toPath().resolve(MARCA));
		if (ligado && !registrado) {
			registrado = true;
			WorldRenderEvents.END.register(contexto -> fimDoQuadro());
		}
		if (ligado != antes) {
			DevilsDenCriaturas.LOGGER.info("[{}] a medida do desenho {} (o arquivo {} na pasta do jogo)", DevilsDenCriaturas.MOD_ID,
					ligado ? "LIGADA" : "desligada", MARCA);
			zerarJanela(System.nanoTime());
		}
	}

	/** Uma criatura desenhada neste quadro (o tempo do desenho dela; os vértices pelo nível e pelas passadas). */
	static void contar(ArvoreDaCriatura arvore, long nanosDoDesenho) {
		int nivel = Math.max(0, Math.min(2, arvore.nivel));
		criaturas++;
		nanos += nanosDoDesenho;
		vertices += (long) arvore.vertices[nivel] * (nivel == 0 && arvore.pele.temUmida() ? 2 : 1);
		NIVEIS[nivel]++;
	}

	/**
	 * Um mob do Nether desenhado neste quadro por um renderizador NOSSO (a retexturização, 03/12/2026): o tempo do desenho dele (o
	 * {@code super.render} inteiro: o corpo, a armadura e o item) e os vértices do corpo pela conta.
	 */
	public static void contarNether(net.minecraft.world.entity.EntityType<?> tipo, long nanosDoDesenho, int verticesDoCorpo) {
		long[] v = NETHER.computeIfAbsent(tipo, t -> new long[3]);
		v[0]++;
		v[1] += nanosDoDesenho;
		v[2] += verticesDoCorpo;
	}

	private static void fimDoQuadro() {
		if (!ligado) {
			return;
		}
		long agora = System.nanoTime();
		if (ultimoFim != 0L) {
			if (nQuadros == quadros.length) {
				quadros = Arrays.copyOf(quadros, quadros.length * 2);
			}
			quadros[nQuadros++] = (agora - ultimoFim) / 1.0e6F;
			somaCriaturas += criaturas;
			somaNanos += nanos;
			somaVertices += vertices;
			for (int i = 0; i < 3; i++) {
				SOMA_NIVEIS[i] += NIVEIS[i];
			}
		}
		ultimoFim = agora;
		criaturas = 0;
		nanos = 0L;
		vertices = 0L;
		Arrays.fill(NIVEIS, 0);
		if (agora - inicioDaJanela >= JANELA_S * 1_000_000_000L && nQuadros > 0) {
			escrever(agora);
		}
	}

	private static void escrever(long agora) {
		float[] q = Arrays.copyOf(quadros, nQuadros);
		Arrays.sort(q);
		double soma = 0;
		for (float f : q) {
			soma += f;
		}
		double medio = soma / nQuadros;
		double p95 = q[Math.min(nQuadros - 1, (int) Math.ceil(nQuadros * 0.95) - 1)];
		double criaturasPorQuadro = somaCriaturas / (double) nQuadros;
		double desenhoMs = somaNanos / 1.0e6 / nQuadros;
		DevilsDenCriaturas.LOGGER.info(String.format(Locale.ROOT,
				"[%s] a medida do desenho (%.1f s, %d quadros): o quadro %.2f ms (%.1f FPS; o p95 %.2f ms); por quadro: %.1f criaturas (os níveis "
						+ "0/1/2: %.1f/%.1f/%.1f), o desenho delas %.3f ms (%.1f%% do quadro), %d vértices; %d árvores guardadas",
				DevilsDenCriaturas.MOD_ID, (agora - inicioDaJanela) / 1.0e9, nQuadros, medio, 1000.0 / medio, p95, criaturasPorQuadro,
				SOMA_NIVEIS[0] / (double) nQuadros, SOMA_NIVEIS[1] / (double) nQuadros, SOMA_NIVEIS[2] / (double) nQuadros, desenhoMs,
				100.0 * desenhoMs / medio, somaVertices / nQuadros, CacheDeArvores.guardadas()));
		if (!NETHER.isEmpty() && nQuadros > 0) {
			StringBuilder b = new StringBuilder();
			long nanosTotal = 0L;
			for (java.util.Map.Entry<net.minecraft.world.entity.EntityType<?>, long[]> e : NETHER.entrySet()) {
				long[] v = e.getValue();
				nanosTotal += v[1];
				b.append(String.format(Locale.ROOT, "; %s %.1f por quadro, %.3f ms, %d vértices", net.minecraft.core.registries.BuiltInRegistries
						.ENTITY_TYPE.getKey(e.getKey()).getPath(), v[0] / (double) nQuadros, v[1] / 1.0e6 / nQuadros, v[2] / nQuadros));
			}
			DevilsDenCriaturas.LOGGER.info(String.format(Locale.ROOT, "[%s] o desenho do Nether (%d quadros): %.3f ms por quadro%s",
					DevilsDenCriaturas.MOD_ID, nQuadros, nanosTotal / 1.0e6 / nQuadros, b));
		}
		zerarJanela(agora);
	}

	private static void zerarJanela(long agora) {
		inicioDaJanela = agora;
		nQuadros = 0;
		somaCriaturas = 0L;
		somaNanos = 0L;
		somaVertices = 0L;
		Arrays.fill(SOMA_NIVEIS, 0L);
		NETHER.clear();
	}
}
