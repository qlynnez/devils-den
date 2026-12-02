package com.devilsden.dev.mapa;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.devilsden.dev.DevilsDenDev;
import com.devilsden.terra.DevilsDenTerra;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.LevelChunk;

/**
 * O comando {@code /dd bedrock RAIO NOME} (o Topo do Nether, etapa 1, 02/12/2026; a especificação, 7.1 e 7.3 item 6; o pedido do dono:
 * "cavando para baixo, chega-se à bedrock e não se passa dela"): gera os chunks inteiros (o FULL, com as cavernas, as features e as nossas
 * obras) num quadrado de RAIO blocos em volta de quem chamou, como o {@code /dd mapa} (até 40 ms por tique), e conta as colunas SEM
 * {@code minecraft:bedrock} no {@code getMinBuildHeight()} (y = −64). Salva em {@code saida/NOME.txt}, por último: o roteiro espera o
 * arquivo com o {@code aguardar_arquivo}. O esperado é 0.
 */
public final class TarefaBedrock {
	private static final long ORCAMENTO_NS = 40_000_000L;
	private static TarefaBedrock atual;

	private final ServerLevel level;
	private final CommandSourceStack fonte;
	private final String nome;
	private final Path arquivo;
	private final int chunkX0;
	private final int chunkZ0;
	private final int ladoChunks;
	private final long inicio = System.currentTimeMillis();
	private final List<String> exemplos = new ArrayList<>();
	private long colunas;
	private long semBedrock;
	private long bedrockAcima;
	private int proximo;

	private TarefaBedrock(CommandSourceStack fonte, BlockPos centro, int raio, String nome) {
		this.level = fonte.getLevel();
		this.fonte = fonte;
		this.nome = nome;
		this.arquivo = fonte.getServer().getServerDirectory().toPath().resolve("saida").resolve(nome + ".txt");
		this.ladoChunks = Math.max(1, (2 * raio) >> 4);
		this.chunkX0 = (centro.getX() >> 4) - this.ladoChunks / 2;
		this.chunkZ0 = (centro.getZ() >> 4) - this.ladoChunks / 2;
	}

	public static boolean emAndamento() {
		return atual != null;
	}

	public static void iniciar(CommandSourceStack fonte, BlockPos centro, int raio, String nome) throws IOException {
		TarefaBedrock tarefa = new TarefaBedrock(fonte, centro, raio, nome);
		Files.createDirectories(tarefa.arquivo.getParent());
		Files.deleteIfExists(tarefa.arquivo);
		atual = tarefa;
		DevilsDenDev.LOGGER.info("[bedrock] '{}': {}x{} chunks a partir do chunk ({}, {})", nome, tarefa.ladoChunks, tarefa.ladoChunks,
				tarefa.chunkX0, tarefa.chunkZ0);
	}

	/** Chamado a cada tique do servidor. */
	public static void tick() {
		if (atual == null) {
			return;
		}
		try {
			if (atual.avancar()) {
				atual = null;
			}
		} catch (Exception e) {
			DevilsDenDev.LOGGER.error("[bedrock] falhou", e);
			atual.fonte.sendFailure(Component.literal("[dd] bedrock falhou: " + e));
			atual = null;
		}
	}

	private boolean avancar() throws IOException {
		int total = this.ladoChunks * this.ladoChunks;
		long limite = System.nanoTime() + ORCAMENTO_NS;
		while (this.proximo < total && System.nanoTime() < limite) {
			this.contar(this.chunkX0 + this.proximo % this.ladoChunks, this.chunkZ0 + this.proximo / this.ladoChunks);
			this.proximo++;
		}
		if (this.proximo < total) {
			return false;
		}
		this.concluir();
		return true;
	}

	private void contar(int chunkX, int chunkZ) {
		LevelChunk chunk = this.level.getChunk(chunkX, chunkZ);
		int fundo = this.level.getMinBuildHeight();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int lz = 0; lz < 16; lz++) {
			for (int lx = 0; lx < 16; lx++) {
				int x = (chunkX << 4) + lx;
				int z = (chunkZ << 4) + lz;
				this.colunas++;
				if (!chunk.getBlockState(pos.set(x, fundo, z)).is(Blocks.BEDROCK)) {
					this.semBedrock++;
					if (this.exemplos.size() < 20) {
						this.exemplos.add("(" + x + ", " + fundo + ", " + z + "): " + chunk.getBlockState(pos));
					}
				}
				// a bedrock que aparece acima da faixa do piso do jogo (de −64 a −60): só para registrar
				for (int y = fundo + 5; y < fundo + 12; y++) {
					if (chunk.getBlockState(pos.set(x, y, z)).is(Blocks.BEDROCK)) {
						this.bedrockAcima++;
					}
				}
			}
		}
	}

	private void concluir() throws IOException {
		long ms = System.currentTimeMillis() - this.inicio;
		StringBuilder s = new StringBuilder();
		s.append(String.format(Locale.ROOT, "bedrock em y=%d (o getMinBuildHeight)%n", this.level.getMinBuildHeight()));
		s.append(String.format(Locale.ROOT, "tipo da dimensao: %s (ermo: %s)%n", this.level.dimensionTypeId().location(),
				DevilsDenTerra.ehTipoDoErmo(this.level)));
		s.append(String.format(Locale.ROOT, "chunks: %d (%dx%d, a partir do chunk %d, %d)%n", this.ladoChunks * this.ladoChunks,
				this.ladoChunks, this.ladoChunks, this.chunkX0, this.chunkZ0));
		s.append(String.format(Locale.ROOT, "colunas: %d%n", this.colunas));
		s.append(String.format(Locale.ROOT, "colunas_sem_bedrock: %d%n", this.semBedrock));
		s.append(String.format(Locale.ROOT, "bedrock_de_y%d_a_y%d: %d%n", this.level.getMinBuildHeight() + 5,
				this.level.getMinBuildHeight() + 11, this.bedrockAcima));
		s.append(String.format(Locale.ROOT, "tempo_ms: %d%n", ms));
		for (String e : this.exemplos) {
			s.append("sem bedrock em ").append(e).append('\n');
		}
		// o arquivo por último (o roteiro espera por ele): escrito num temporário e movido
		Path tmp = this.arquivo.resolveSibling(this.nome + ".tmp");
		Files.writeString(tmp, s.toString(), StandardCharsets.UTF_8);
		Files.move(tmp, this.arquivo, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
		String resumo = "[dd] bedrock '" + this.nome + "': " + this.semBedrock + " colunas sem bedrock de " + this.colunas + " (" + ms + " ms)";
		DevilsDenDev.LOGGER.info(resumo);
		this.fonte.sendSuccess(() -> Component.literal(resumo), false);
	}
}
