package com.devilsden.dev.mapa;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import javax.imageio.ImageIO;

import com.devilsden.dev.DevilsDenDev;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Gera um quadrado do mundo e salva, em {@code saida/<nome>/}:
 * <ul>
 * <li>{@code mapa_blocos.png}: visto de cima, com a cor de mapa de cada bloco e o relevo sombreado;</li>
 * <li>{@code mapa_biomas.png}: um bioma por cor, com a legenda e a porcentagem de área;</li>
 * <li>{@code mapa_altura.png}: a altura do chão em tons de cinza;</li>
 * <li>{@code contagem.json}: blocos de água e lava, todos os blocos, o bloco do topo, os biomas, as
 * alturas e os mobs da área;</li>
 * <li>{@code PRONTO}: aparece por último, para o roteiro saber que terminou.</li>
 * </ul>
 * Os chunks são gerados aos poucos, até 40 ms por tick, para o jogo não congelar.
 */
public final class TarefaMapa {
	private static final long ORCAMENTO_NS = 40_000_000L;
	private static TarefaMapa atual;

	private final ServerLevel level;
	private final CommandSourceStack fonte;
	private final String nome;
	private final Path pasta;
	private final int chunkX0;
	private final int chunkZ0;
	private final int ladoChunks;
	private final int x0;
	private final int z0;
	private final int largura;
	private final int[] altura;
	private final int[] cor;
	private final short[] bioma;
	private final List<String> biomas = new ArrayList<>();
	private final Map<String, Integer> indiceBioma = new HashMap<>();
	private final Map<String, Long> blocos = new TreeMap<>();
	private final Map<String, Long> topo = new TreeMap<>();
	private final Map<String, Map<String, Long>> topoPorBioma = new HashMap<>();
	/** Todo fluido, pelo nome. ⚠ Os líquidos do Devils Den são da família "água" do jogo (tag water): contar pela tag inflaria a água comum. */
	private final Map<String, Long> fluidos = new TreeMap<>();
	private final long inicio = System.currentTimeMillis();
	private long agua;
	private long lava;
	private int proximo;

	private TarefaMapa(CommandSourceStack fonte, BlockPos centro, int raio, String nome) {
		this.level = fonte.getLevel();
		this.fonte = fonte;
		this.nome = nome;
		this.pasta = fonte.getServer().getServerDirectory().toPath().resolve("saida").resolve(nome);
		this.ladoChunks = Math.max(1, (2 * raio) >> 4);
		this.chunkX0 = (centro.getX() >> 4) - this.ladoChunks / 2;
		this.chunkZ0 = (centro.getZ() >> 4) - this.ladoChunks / 2;
		this.x0 = this.chunkX0 << 4;
		this.z0 = this.chunkZ0 << 4;
		this.largura = this.ladoChunks << 4;
		this.altura = new int[this.largura * this.largura];
		this.cor = new int[this.largura * this.largura];
		this.bioma = new short[this.largura * this.largura];
	}

	public static boolean emAndamento() {
		return atual != null;
	}

	public static void iniciar(CommandSourceStack fonte, BlockPos centro, int raio, String nome) throws IOException {
		TarefaMapa tarefa = new TarefaMapa(fonte, centro, raio, nome);
		Files.createDirectories(tarefa.pasta);
		Files.deleteIfExists(tarefa.pasta.resolve("PRONTO"));
		atual = tarefa;
		DevilsDenDev.LOGGER.info("[mapa] '{}': {}x{} chunks a partir de ({}, {})", nome, tarefa.ladoChunks, tarefa.ladoChunks, tarefa.x0, tarefa.z0);
	}

	/** Chamado a cada tick do servidor. */
	public static void tick() {
		if (atual == null) {
			return;
		}
		try {
			if (atual.avancar()) {
				atual = null;
			}
		} catch (Exception e) {
			DevilsDenDev.LOGGER.error("[mapa] falhou", e);
			atual.fonte.sendFailure(Component.literal("[dd] mapa falhou: " + e));
			atual = null;
		}
	}

	private boolean avancar() throws IOException {
		int total = this.ladoChunks * this.ladoChunks;
		long limite = System.nanoTime() + ORCAMENTO_NS;
		while (this.proximo < total && System.nanoTime() < limite) {
			this.processar(this.chunkX0 + this.proximo % this.ladoChunks, this.chunkZ0 + this.proximo / this.ladoChunks);
			this.proximo++;
		}
		if (this.proximo < total) {
			return false;
		}
		this.concluir();
		return true;
	}

	private void processar(int chunkX, int chunkZ) {
		LevelChunk chunk = this.level.getChunk(chunkX, chunkZ);
		for (int lz = 0; lz < 16; lz++) {
			for (int lx = 0; lx < 16; lx++) {
				int wx = (chunkX << 4) + lx;
				int wz = (chunkZ << 4) + lz;
				// ⚠ ChunkAccess.getHeight JÁ devolve o bloco do topo (Level.getHeight é que devolve o ar
				// acima). Um "- 1" aqui fez o primeiro mapa mostrar terra no lugar da grama, e até "ar".
				int y = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, lx, lz);
				BlockPos pos = new BlockPos(wx, y, wz);
				BlockState estado = chunk.getBlockState(pos);
				int i = (wz - this.z0) * this.largura + (wx - this.x0);
				this.altura[i] = y;
				this.cor[i] = estado.getMapColor(this.level, pos).col;
				String idBloco = BuiltInRegistries.BLOCK.getKey(estado.getBlock()).toString();
				this.topo.merge(idBloco, 1L, Long::sum);
				String id = this.level.getBiome(pos).unwrapKey().map(k -> k.location().toString()).orElse("?");
				this.topoPorBioma.computeIfAbsent(id, k -> new TreeMap<>()).merge(idBloco, 1L, Long::sum);
				this.bioma[i] = (short) (int) this.indiceBioma.computeIfAbsent(id, k -> {
					this.biomas.add(k);
					return this.biomas.size() - 1;
				});
			}
		}
		for (LevelChunkSection secao : chunk.getSections()) {
			if (secao.hasOnlyAir()) {
				continue;
			}
			secao.getStates().count((estado, n) -> {
				if (estado.isAir()) {
					return;
				}
				this.blocos.merge(BuiltInRegistries.BLOCK.getKey(estado.getBlock()).toString(), (long) n, Long::sum);
				FluidState fluido = estado.getFluidState();
				if (!fluido.isEmpty()) {
					String idFluido = BuiltInRegistries.FLUID.getKey(fluido.getType()).toString();
					this.fluidos.merge(idFluido, (long) n, Long::sum);
					if (idFluido.equals("minecraft:water") || idFluido.equals("minecraft:flowing_water")) {
						this.agua += n;
					} else if (idFluido.equals("minecraft:lava") || idFluido.equals("minecraft:flowing_lava")) {
						this.lava += n;
					}
				}
			});
		}
	}

	private void concluir() throws IOException {
		Map<String, Integer> entidades = new TreeMap<>();
		for (Entity e : this.level.getAllEntities()) {
			if (e instanceof ServerPlayer) {
				continue;
			}
			int ex = e.getBlockX();
			int ez = e.getBlockZ();
			if (ex >= this.x0 && ez >= this.z0 && ex < this.x0 + this.largura && ez < this.z0 + this.largura) {
				entidades.merge(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString(), 1, Integer::sum);
			}
		}

		int min = Integer.MAX_VALUE;
		int max = Integer.MIN_VALUE;
		long soma = 0;
		long[] porBioma = new long[this.biomas.size()];
		Map<Integer, Long> faixas = new TreeMap<>();
		for (int i = 0; i < this.altura.length; i++) {
			int h = this.altura[i];
			min = Math.min(min, h);
			max = Math.max(max, h);
			soma += h;
			porBioma[this.bioma[i]]++;
			faixas.merge(Math.floorDiv(h, 16) * 16, 1L, Long::sum);
		}

		this.salvarImagens(min, max, porBioma);

		int colunas = this.altura.length;
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("nome", this.nome);
		json.put("semente", this.level.getSeed());
		json.put("area", Map.of("x0", this.x0, "z0", this.z0, "largura_blocos", this.largura, "chunks", this.ladoChunks * this.ladoChunks));
		json.put("blocos_de_agua", this.agua);
		json.put("blocos_de_lava", this.lava);
		json.put("fluidos", this.fluidos);
		Map<String, String> biomasPct = new LinkedHashMap<>();
		for (int b = 0; b < this.biomas.size(); b++) {
			biomasPct.put(this.biomas.get(b), String.format("%.1f%%", 100.0 * porBioma[b] / colunas));
		}
		json.put("biomas_area", biomasPct);
		Map<String, Object> alturas = new LinkedHashMap<>();
		alturas.put("min", min);
		alturas.put("max", max);
		alturas.put("media", Math.round(10.0 * soma / colunas) / 10.0);
		Map<String, String> histograma = new LinkedHashMap<>();
		faixas.forEach((ini, n) -> histograma.put(ini + " a " + (ini + 15), String.format("%.1f%%", 100.0 * n / colunas)));
		alturas.put("histograma_colunas", histograma);
		json.put("altura_do_chao", alturas);
		json.put("mobs_na_area", entidades);
		json.put("bloco_do_topo", ordenarPorValor(this.topo, 25));
		Map<String, Map<String, String>> porBiomaPct = new TreeMap<>();
		this.topoPorBioma.forEach((b, contagem) -> {
			long colunasDoBioma = contagem.values().stream().mapToLong(Long::longValue).sum();
			Map<String, String> pct = new LinkedHashMap<>();
			ordenarPorValor(contagem, 8).forEach((bloco, n) -> pct.put(bloco, String.format("%.1f%%", 100.0 * n / colunasDoBioma)));
			porBiomaPct.put(b, pct);
		});
		json.put("topo_por_bioma", porBiomaPct);
		json.put("todos_os_blocos", ordenarPorValor(this.blocos, 60));
		json.put("tempo_ms", System.currentTimeMillis() - this.inicio);

		Gson gson = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
		Files.writeString(this.pasta.resolve("contagem.json"), gson.toJson(json), StandardCharsets.UTF_8);
		Files.writeString(this.pasta.resolve("PRONTO"), "ok");

		String resumo = String.format("[dd] mapa '%s' pronto: %d chunks, água=%d, lava=%d, %d bioma(s), %d mob(s), %.1f s",
				this.nome, this.ladoChunks * this.ladoChunks, this.agua, this.lava, this.biomas.size(),
				entidades.values().stream().mapToInt(Integer::intValue).sum(), (System.currentTimeMillis() - this.inicio) / 1000.0);
		DevilsDenDev.LOGGER.info(resumo);
		this.fonte.sendSuccess(() -> Component.literal(resumo), false);
	}

	private void salvarImagens(int min, int max, long[] porBioma) throws IOException {
		BufferedImage imgBlocos = new BufferedImage(this.largura, this.largura, BufferedImage.TYPE_INT_RGB);
		BufferedImage imgAltura = new BufferedImage(this.largura, this.largura, BufferedImage.TYPE_INT_RGB);
		int painel = 300;
		int alturaImg = Math.max(this.largura, 24 + 20 * this.biomas.size());
		BufferedImage imgBiomas = new BufferedImage(this.largura + painel, alturaImg, BufferedImage.TYPE_INT_RGB);
		for (int z = 0; z < this.largura; z++) {
			for (int x = 0; x < this.largura; x++) {
				int i = z * this.largura + x;
				int norte = z > 0 ? this.altura[i - this.largura] : this.altura[i];
				imgBlocos.setRGB(x, z, Cores.sombrear(this.cor[i], this.altura[i], norte));
				imgAltura.setRGB(x, z, Cores.deAltura(this.altura[i], min, max));
				imgBiomas.setRGB(x, z, Cores.sombrear(Cores.deBioma(this.biomas.get(this.bioma[i]), this.bioma[i]), this.altura[i], norte));
			}
		}
		this.desenharLegenda(imgBiomas, porBioma);
		ImageIO.write(imgBlocos, "png", this.pasta.resolve("mapa_blocos.png").toFile());
		ImageIO.write(imgAltura, "png", this.pasta.resolve("mapa_altura.png").toFile());
		ImageIO.write(imgBiomas, "png", this.pasta.resolve("mapa_biomas.png").toFile());
	}

	private void desenharLegenda(BufferedImage img, long[] porBioma) {
		try {
			Graphics2D g = img.createGraphics();
			g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
			g.setColor(new Color(0x202020));
			g.fillRect(this.largura, 0, img.getWidth() - this.largura, img.getHeight());
			g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
			int colunas = this.altura.length;
			for (int b = 0; b < this.biomas.size(); b++) {
				int y = 12 + 20 * b;
				g.setColor(new Color(Cores.deBioma(this.biomas.get(b), b)));
				g.fillRect(this.largura + 10, y, 14, 14);
				g.setColor(Color.WHITE);
				g.drawString(String.format("%s  %.1f%%", this.biomas.get(b), 100.0 * porBioma[b] / colunas), this.largura + 30, y + 12);
			}
			g.dispose();
		} catch (Throwable t) {
			DevilsDenDev.LOGGER.warn("[mapa] sem legenda (fonte indisponível?): {}", t.toString());
		}
	}

	private static Map<String, Long> ordenarPorValor(Map<String, Long> mapa, int limite) {
		Map<String, Long> saida = new LinkedHashMap<>();
		mapa.entrySet().stream()
				.sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
				.limit(limite)
				.forEach(e -> saida.put(e.getKey(), e.getValue()));
		return saida;
	}
}
