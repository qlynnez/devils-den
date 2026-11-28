package com.devilsden.dev.gametest;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.entidade.Ordem;
import com.devilsden.criaturas.genoma.Assinaturas;
import com.devilsden.criaturas.genoma.Genomas;
import com.devilsden.criaturas.goals.abrigo.MarcaDoPosto;
import com.devilsden.criaturas.noite.DiretorDaNoite;
import com.devilsden.criaturas.noite.EstadoDaNoite;
import com.devilsden.criaturas.noite.JanelaDaNoite;
import com.devilsden.criaturas.noite.ModoDeMedida;
import com.devilsden.criaturas.noite.RegraDoSusto;
import com.devilsden.criaturas.noite.RegistroDaNoite;
import com.devilsden.criaturas.noite.TesteDoDiretor;
import com.devilsden.dev.DevilsDenDev;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * O JOGADOR SINTÉTICO (a V5, pacote 2, a calibração, 20/11/2026; a família dev-gt-v5; o pedido da V5, 4.P2.2; a lista da V5, V5-P2-02). As
 * metas (PROPOSTA do plano, 2.1): o PARADO morre em 40 a 70% das caçadas da N3; o CORREDOR sem luz, em 10 a 25%; com a luz e o fogo bem usados
 * (a TOCHA), em menos de 5%; o abrigo sem defesa (o ENCAIXOTADO) é rompido em ≥ 50% das noites da N5. O LUTADOR (a espada de ferro, sem luz)
 * entra para a régua.
 * <p>
 * <b>Só roda com a chave:</b> a variável de ambiente {@code DEVILSDEN_CALIBRACAO} ({@code 1}, ou as chaves {@code arenas=8,rodadas=13,janela=240,
 * politicas=PARADO+CORREDOR,saber=0}); sem ela, o teste passa na hora (o trem não paga a calibração). O servidor do GameTest roda os tiques
 * sem esperar o relógio: a hora de jogo da calibração (~50 min) passa em bem menos tempo de máquina, e nenhum número daqui é de tempo.
 * <p>
 * <b>As arenas:</b> no mundo plano do GameTest, longe das estruturas dos testes (a partir de x = z = 3.000), uma linha por política e uma
 * coluna por arena, a 256 blocos uma da outra (a criatura vê no máximo 64: uma arena não enxerga a outra). Em cada RODADA, cada arena ganha um
 * jogador sintético NOVO (o jogador em sobrevivência da V0, que não tica: a política o move, o vira, bate e come por ele) e a caçadora do
 * diretor de verdade ({@code TesteDoDiretor.porCacadora}: a semente escolhida pela memória e pelo contexto, a ordem CAÇAR, a noite N; a mente
 * do diretor a adota no 1º passo e dosa a pista quando ela o perde), nascida a 24 a 64 blocos, fora da vista dele (atrás, ±90°). O diretor do
 * mundo roda tique a tique por aqui (o mundo plano não é o do Devils Den); o relógio de cada rodada começa às 13.100 de um dia novo. O golpe é
 * virtual ({@link ModoDeMedida}): a 1ª morte virtual acaba a caçada daquela arena; a janela (240 s, a duração típica da caçada da N3 até as
 * 23.000) acaba as outras. {@code saber}: 0 (o jogo de hoje: ela nasce sabendo onde ele está) ou R &gt; 0 (a variante: ela nasce só com a
 * região, a R blocos dele, na PROCURA; a alavanca proposta do diretor).
 * <p>
 * <b>As políticas</b> (a lista, V5-P2-02): PARADO (de pé, sem luz, olhando para um lado só); CORREDOR (sem luz: com ela a ≤ 24 blocos, corre
 * para longe, dentro do círculo de 40 blocos da arena; a ≥ 32, para e fica quieto; corre só com a fome acima de 6, e a corrida gasta a fome
 * como no jogo, 0,1 por metro); LUTADOR (sem luz, a espada de ferro: de frente para ela, o golpe carregado a cada 13 tiques a ≤ 3 blocos;
 * atordoada ela, corre para longe até ela voltar); TOCHA (a tocha na mão, sempre de frente para ela, e o fogo aos pés dela a ≤ 3,5 blocos na
 * frente dele, o isqueiro a cada 3 s); ENCAIXOTADO (na N5, dentro de uma caixa de pedregulho posto, 3 × 3 × 3, sem luz).
 * <p>
 * <b>O susto</b> (a J3, 26/11/2026): a chave {@code susto=1} (o padrão: o jogo de hoje, com o susto que mata no escuro) ou {@code susto=0}
 * (a caçada de antes) põe a regra {@code sustoNoEscuro} no lote da calibração (no servidor do GameTest ela nasce desligada:
 * {@code RegraDoSusto}); no fim, ela volta a desligada. As linhas sem luz (o PARADO, o CORREDOR, o LUTADOR, o ENCAIXOTADO) medem o susto;
 * a morte por ele é a do jogo, virtual ({@code [noite] susto_morte} no {@code noite.csv}).
 * <p>
 * A saída: {@code saida/sintetico/cacadas.csv} (uma linha por caçada) e {@code saida/sintetico/noite.csv} (o registro do diretor), na pasta
 * do servidor do GameTest; o {@code lab/calibra_noite.py sintetico} lê e compara com as metas.
 */
public class GameTestsV5Calibracao implements FabricGameTest {
	static final String CHAVE = "DEVILSDEN_CALIBRACAO";
	static final String CABECALHO = "rodada,politica,saber,arena,noite,semente,assinatura,temperamento,escala,velocidade,dist_nascer,desfecho,"
			+ "t_morte_s,t_contato_s,dist_min,golpes,dano,curado,atordoamentos,fogos,espadadas,brecha_s,comida_fim,plano,sustos";
	static final int X0 = 3_000;
	static final int Z0 = 3_000;
	static final int ENTRE = 256;
	static final double CIRCULO = 40.0;
	static final double CORRE_A = 24.0;
	static final double PARA_A = 32.0;
	static final double ANDAR = 4.317 / 20.0;
	static final double CORRER = 5.612 / 20.0;
	static final int ESPADA_A_CADA = 13;
	static final float ESPADA = 6.0F;
	static final double ESPADA_ALCANCE = 3.0;
	static final double FOGO_ALCANCE = 3.5;
	static final int FOGO_A_CADA = 60;
	static final int TENTATIVAS = 40;
	/** O raio, em chunks, dos chunks forçados em volta do centro de cada arena (13 × 13: 96 blocos para cada lado). */
	static final int RAIO_FORCADO = 6;
	/** A espera máxima, em tiques, dos chunks forçados antes da 1ª rodada. */
	static final int ESPERA_INICIAL = 200_000;
	/** A folga da rodada além da janela (o nascer que esperou os chunks). */
	static final int TETO_DA_RODADA = 600;
	/** Os tiques que a arena espera os chunks tiquetarem antes de desistir da rodada. */
	static final int ESPERA_DOS_CHUNKS = 400;
	static final int RELOGIO_DA_RODADA = 13_100;

	enum Politica {
		PARADO(3), CORREDOR(3), LUTADOR(3), TOCHA(3), ENCAIXOTADO(5);

		final int noite;

		Politica(int noite) {
			this.noite = noite;
		}
	}

	enum Desfecho {
		MORREU, SOBREVIVEU, SEM_CRIATURA
	}

	/**
	 * Uma linha de arenas: a política e as variantes. {@code saber}: 0 (ela nasce sabendo onde ele está, o jogo de hoje) ou o raio da região; {@code
	 * alerta}: a distância em que o jogador sintético percebe a criatura e reage (o corredor foge, a tocha vira; 24 sem dizer); {@code noite}: o
	 * degrau (o da política sem dizer).
	 */
	record Linha(Politica politica, int saber, double alerta, int noite) {
		String nome() {
			return this.politica + (this.saber > 0 ? " saber " + this.saber : "") + (this.alerta != CORRE_A ? " alerta " + (int) this.alerta : "")
					+ (this.noite != this.politica.noite ? " N" + this.noite : "");
		}
	}

	/**
	 * A configuração (as chaves da variável de ambiente): {@code arenas}, {@code rodadas}, {@code janela} (s), e as linhas, ou por
	 * {@code politicas=PARADO+CORREDOR} com {@code saber=0+24} (a tocha e o lutador só no 1º saber), ou uma a uma por
	 * {@code linhas=PARADO:saber=40;CORREDOR:alerta=16;ENCAIXOTADO:saber=12:noite=5}.
	 */
	record Config(int arenas, int rodadas, int janelaS, List<Linha> linhas, boolean susto) {
		static Config de(String texto) {
			Map<String, String> k = new LinkedHashMap<>();
			for (String par : texto.split(",")) {
				String[] kv = par.split("=", 2);
				if (kv.length == 2) {
					k.put(kv[0].strip().toLowerCase(Locale.ROOT), kv[1].strip());
				}
			}
			List<Linha> linhas = new ArrayList<>();
			if (k.containsKey("linhas")) {
				for (String l : k.get("linhas").split(";")) {
					String[] partes = l.strip().split(":");
					Politica p = Politica.valueOf(partes[0].strip().toUpperCase(Locale.ROOT));
					int saber = 0;
					double alerta = CORRE_A;
					int noite = p.noite;
					for (int i = 1; i < partes.length; i++) {
						String[] kv = partes[i].split("=", 2);
						switch (kv[0].strip().toLowerCase(Locale.ROOT)) {
							case "saber" -> saber = Integer.parseInt(kv[1].strip());
							case "alerta" -> alerta = Double.parseDouble(kv[1].strip());
							case "noite" -> noite = Integer.parseInt(kv[1].strip());
							default -> throw new IllegalArgumentException("a chave da linha é saber, alerta ou noite: " + partes[i]);
						}
					}
					linhas.add(new Linha(p, saber, alerta, noite));
				}
			} else {
				List<Integer> sab = new ArrayList<>();
				for (String s : k.getOrDefault("saber", "0").split("\\+")) {
					sab.add(Integer.parseInt(s.strip()));
				}
				for (String nome : k.getOrDefault("politicas", "PARADO+CORREDOR+LUTADOR+TOCHA+ENCAIXOTADO").split("\\+")) {
					Politica p = Politica.valueOf(nome.strip().toUpperCase(Locale.ROOT));
					for (int saber : sab) {
						if ((p == Politica.TOCHA || p == Politica.LUTADOR) && saber != sab.get(0)) {
							continue;
						}
						linhas.add(new Linha(p, saber, CORRE_A, p.noite));
					}
				}
			}
			return new Config(Integer.parseInt(k.getOrDefault("arenas", "8")), Integer.parseInt(k.getOrDefault("rodadas", "13")),
					Integer.parseInt(k.getOrDefault("janela", "240")), linhas, !"0".equals(k.getOrDefault("susto", "1")));
		}
	}

	/** Uma arena: o lugar fixo e a caçada da rodada. */
	static final class Arena {
		final Linha linha;
		final Politica politica;
		final int saber;
		final int indice;
		final BlockPos centro;
		ServerPlayer jogador;
		CriaturaDoVirus criatura;
		RandomSource sorte;
		int tentativas;
		int esperas;
		BlockPos lugar;
		boolean feita;
		int golpesNoFim;
		int sustosNoFim;
		float danoNoFim;
		float curadoNoFim;
		Desfecho desfecho;
		long nasceu = -1;
		long morreu = -1;
		long contato = -1;
		long brecha = -1;
		double distNascer = -1;
		double distMin = Double.MAX_VALUE;
		int atordoamentos;
		int fogos;
		int espadadas;
		long proximoGolpe;
		long proximoFogo;
		Fase faseAntes;
		float olhar;
		final List<BlockPos> caixa = new ArrayList<>();

		Arena(Linha linha, int indice, BlockPos centro) {
			this.linha = linha;
			this.politica = linha.politica();
			this.saber = linha.saber();
			this.indice = indice;
			this.centro = centro;
		}
	}

	@GameTest(template = EMPTY_STRUCTURE, batch = "v5_calibracao", timeoutTicks = 1_000_000, required = false)
	public void oJogadorSintetico(GameTestHelper ajudante) {
		String chave = System.getenv(CHAVE);
		if (chave == null || chave.isBlank() || chave.strip().equals("0")) {
			ajudante.succeed();
			return;
		}
		Calibracao c = new Calibracao(ajudante, Config.de(chave.strip().equals("1") ? "" : chave));
		ajudante.onEachTick(c::tique);
	}

	/**
	 * A MORTE DO MODO DE MEDIDA SEGUE A REGRA DA NOITE (o conserto de 21/11/2026, sobre a regra nova da graça da V5-p1; roda SEMPRE, no trem, num
	 * lote só dele: o modo de medida é do servidor inteiro). De noite, com o modo ligado (com a graça), três jogadores de teste:
	 * <ol>
	 * <li>a morte VIRTUAL pelo golpe da caçadora dele: a graça (o {@code pego}), a noite marcada ({@code morreu}) e a sequência zerada;</li>
	 * <li>a morte de verdade pela QUEDA, sem criatura nenhuma atrás dele: a morte é cancelada (ele fica vivo, a vida cheia), a noite marcada, a
	 * sequência zerada e NADA de graça (a caçada segue);</li>
	 * <li>a morte pela QUEDA com uma caçadora na CAÇA atrás dele a 6 blocos: a graça (ela o pegou na fuga).</li>
	 * </ol>
	 * Espera 70 tiques antes (o jogador recém-posto não se fere nos primeiros 60: o {@code spawnInvulnerableTime}); as criaturas nascem depois
	 * da espera, e a caçadora da 3ª vai para a CAÇA na hora (sem esperar sair da terra). O modo desliga no fim, aconteça o que acontecer.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v5_calibracao_morte", timeoutTicks = 200)
	public void aMorteDoModoSegueARegraDaNoite(GameTestHelper ajudante) {
		ServerLevel level = ajudante.getLevel();
		long relogioAntes = level.getDayTime();
		long dia = Math.floorDiv(level.getDayTime(), (long) JanelaDaNoite.DIA) + 2L;
		level.setDayTime(dia * JanelaDaNoite.DIA + 18_000L);
		TesteDoDiretor.esquecerRelogio(level);
		ServerPlayer j1 = jogadorEm(ajudante, new BlockPos(1, 1, 1));
		ServerPlayer j2 = jogadorEm(ajudante, new BlockPos(25, 1, 1));
		ServerPlayer j3 = jogadorEm(ajudante, new BlockPos(1, 1, 30));
		for (ServerPlayer j : List.of(j1, j2, j3)) {
			TesteDoDiretor.abrirNoite(level, j);
			TesteDoDiretor.jogador(level, j.getUUID()).sequencia = 3;
		}
		ajudante.runAfterDelay(70, () -> {
			EstadoDaNoite.Jogador e1 = TesteDoDiretor.jogador(level, j1.getUUID());
			EstadoDaNoite.Jogador e2 = TesteDoDiretor.jogador(level, j2.getUUID());
			EstadoDaNoite.Jogador e3 = TesteDoDiretor.jogador(level, j3.getUUID());
			List<CriaturaDoVirus> criaturas = new ArrayList<>();
			boolean vivo2;
			float vida2;
			int canceladas2;
			try {
				ModoDeMedida.ligar(true, true);
				// 1. a morte virtual pelo golpe da caçadora dele
				CriaturaDoVirus c1 = TesteDoDiretor.porCacadora(level, j1, ajudante.absolutePos(new BlockPos(1, 1, 7)));
				ajudante.assertTrue(c1 != null, "a caçadora do 1º não nasceu");
				criaturas.add(c1);
				ModoDeMedida.golpe(j1, c1, 100.0F);
				// 2. a queda sem ela por perto
				j2.hurt(level.damageSources().fall(), 100.0F);
				vivo2 = j2.isAlive();
				vida2 = j2.getHealth();
				ModoDeMedida.DoJogador d2 = ModoDeMedida.doJogador(j2.getUUID());
				canceladas2 = d2 == null ? 0 : d2.mortesCanceladas;
				// 3. a queda com a caçadora na CAÇA atrás dele, a 6 blocos
				CriaturaDoVirus c3 = TesteDoDiretor.porCacadora(level, j3, ajudante.absolutePos(new BlockPos(1, 1, 36)));
				ajudante.assertTrue(c3 != null, "a caçadora do 3º não nasceu");
				criaturas.add(c3);
				c3.definirFase(Fase.CACA);
				c3.setTarget(j3);
				j3.hurt(level.damageSources().fall(), 100.0F);
			} finally {
				ModoDeMedida.ligar(false);
				for (CriaturaDoVirus c : criaturas) {
					if (c != null && !c.isRemoved()) {
						c.discard();
					}
				}
			}
			ajudante.assertTrue(e1.pego && e1.morreu, "a morte virtual pela caçadora: pego " + e1.pego + ", morreu " + e1.morreu);
			ajudante.assertTrue(e1.sequencia == 0, "a morte virtual não zerou a sequência: " + e1.sequencia);
			ajudante.assertTrue(vivo2 && vida2 >= j2.getMaxHealth() && canceladas2 == 1,
					"a queda não foi cancelada: vivo " + vivo2 + ", a vida " + vida2 + ", canceladas " + canceladas2);
			ajudante.assertTrue(e2.morreu && !e2.pego, "a queda sem ela: morreu " + e2.morreu + ", pego " + e2.pego + " (a graça só se ela o pegou)");
			ajudante.assertTrue(e2.sequencia == 0, "a queda não zerou a sequência: " + e2.sequencia);
			ajudante.assertTrue(e3.pego && e3.morreu, "a queda com ela atrás, a 6 blocos: pego " + e3.pego + ", morreu " + e3.morreu);
			for (ServerPlayer j : List.of(j1, j2, j3)) {
				TesteDoDiretor.esquecer(level, j.getUUID());
				ModoDeMedida.esquecer(j.getUUID());
				if (!j.isRemoved()) {
					GameTestsV0.remover(ajudante, j);
				}
			}
			level.setDayTime(relogioAntes);
			TesteDoDiretor.esquecerRelogio(level);
			ajudante.succeed();
		});
	}

	static ServerPlayer jogadorEm(GameTestHelper ajudante, BlockPos relativo) {
		ServerPlayer j = GameTestsV0.jogadorEmSobrevivencia(ajudante);
		BlockPos p = ajudante.absolutePos(relativo);
		j.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0.0F, 0.0F);
		return j;
	}

	/** A condução da calibração, tique a tique. */
	static final class Calibracao {
		final GameTestHelper ajudante;
		final ServerLevel level;
		final MinecraftServer servidor;
		final Config config;
		final List<Arena> arenas = new ArrayList<>();
		final Path pasta;
		final List<long[]> forcados = new ArrayList<>();
		final Map<String, int[]> contas = new LinkedHashMap<>();
		boolean pronto;
		long esperaDosChunks;
		int rodada;
		long inicioDaRodada = -1;
		long relogioAntes = Long.MIN_VALUE;
		long dia;
		boolean acabou;

		Calibracao(GameTestHelper ajudante, Config config) {
			this.ajudante = ajudante;
			this.level = ajudante.getLevel();
			this.servidor = this.level.getServer();
			this.config = config;
			this.pasta = this.servidor.getServerDirectory().toPath().resolve("saida").resolve("sintetico");
			int linha = 0;
			for (Linha l : config.linhas()) {
				{
					for (int i = 0; i < config.arenas(); i++) {
						int x = X0 + i * ENTRE;
						int z = Z0 + linha * ENTRE;
						this.level.getChunk(x >> 4, z >> 4);
						int y = this.level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
						this.arenas.add(new Arena(l, i, new BlockPos(x, y, z)));
						// os chunks da arena FORÇADOS (o bilhete do jogo, nível 31: as entidades tiquetam) durante a calibração inteira: o servidor
						// do GameTest vem com a distância de simulação 0, e a criatura a 64 blocos do jogador ficaria parada
						for (int dx = -RAIO_FORCADO; dx <= RAIO_FORCADO; dx++) {
							for (int dz = -RAIO_FORCADO; dz <= RAIO_FORCADO; dz++) {
								int cx = (x >> 4) + dx;
								int cz = (z >> 4) + dz;
								if (this.level.setChunkForced(cx, cz, true)) {
									this.forcados.add(new long[] { cx, cz });
								}
							}
						}
					}
					linha++;
				}
			}
			this.dia = Math.floorDiv(this.level.getDayTime(), (long) JanelaDaNoite.DIA) + 10L;
			try {
				Files.createDirectories(this.pasta);
				Files.writeString(this.pasta.resolve("cacadas.csv"), CABECALHO + "\n", StandardCharsets.UTF_8);
				Files.deleteIfExists(this.pasta.resolve("noite.csv"));
				RegistroDaNoite.ligar(this.pasta.resolve("noite.csv"));
			} catch (IOException e) {
				throw new IllegalStateException("a pasta da calibração não abriu: " + e, e);
			}
			ModoDeMedida.ligar(true, true);
			// a J3: o susto que mata no escuro na calibração pela chave (o padrão: ligado, o jogo de hoje)
			RegraDoSusto.definir(this.level, config.susto());
			DevilsDenDev.LOGGER.info("[calibracao] {} arenas ({} por política e saber), {} rodadas de {} s; as políticas {}; o saber {}; o susto {}; "
					+ "a saída em {}", this.arenas.size(), config.arenas(), config.rodadas(), config.janelaS(),
					config.linhas().stream().map(Linha::nome).toList(), "-", config.susto() ? "ligado" : "desligado", this.pasta);
		}

		void tique() {
			if (this.acabou) {
				return;
			}
			try {
				this.tiqueDeVerdade();
			} catch (RuntimeException e) {
				// o modo de medida e o registro são do servidor inteiro: o erro não pode deixá-los ligados para os lotes seguintes
				this.desligarTudo();
				this.acabou = true;
				DevilsDenDev.LOGGER.error("[calibracao] PAROU na rodada {}: {}", this.rodada, e.toString(), e);
				throw e;
			}
		}

		void desligarTudo() {
			ModoDeMedida.ligar(false);
			RegraDoSusto.definir(this.level, false);
			RegistroDaNoite.desligar();
			for (long[] c : this.forcados) {
				this.level.setChunkForced((int) c[0], (int) c[1], false);
			}
			this.forcados.clear();
		}

		/** Todas as arenas com o centro e os 4 cantos (a 5 chunks) tiquetando? */
		boolean chunksProntos() {
			int d = (RAIO_FORCADO - 1) * 16;
			for (Arena a : this.arenas) {
				for (int[] o : new int[][] { { 0, 0 }, { d, d }, { -d, d }, { d, -d }, { -d, -d } }) {
					if (!this.level.isPositionEntityTicking(a.centro.offset(o[0], 0, o[1]))) {
						return false;
					}
				}
			}
			return true;
		}

		void tiqueDeVerdade() {
			long agora = this.level.getGameTime();
			if (!this.pronto) {
				// a espera dos chunks forçados (a geração do mundo plano é do fundo): a 1ª rodada só começa com todos tiquetando
				if (this.chunksProntos()) {
					this.pronto = true;
					DevilsDenDev.LOGGER.info("[calibracao] os {} chunks forçados das arenas tiquetam (a espera: {} tiques)", this.forcados.size(),
							this.esperaDosChunks);
				} else {
					if (++this.esperaDosChunks % 400 == 0) {
						DevilsDenDev.LOGGER.info("[calibracao] esperando os chunks das arenas: {} tiques", this.esperaDosChunks);
					}
					if (this.esperaDosChunks > ESPERA_INICIAL) {
						throw new IllegalStateException("os chunks das arenas não tiquetaram em " + ESPERA_INICIAL + " tiques");
					}
					return;
				}
			}
			if (this.inicioDaRodada < 0) {
				this.comecarRodada(agora);
				return;
			}
			// o relógio anda (o servidor do GameTest tem o ciclo do dia ligado; se alguém o parou, anda por aqui)
			long dt = this.level.getDayTime();
			if (dt == this.relogioAntes) {
				this.level.setDayTime(dt + 1);
			}
			this.relogioAntes = this.level.getDayTime();
			TesteDoDiretor.tique(this.level);
			boolean todas = true;
			long tiques = agora - this.inicioDaRodada;
			for (Arena a : this.arenas) {
				if (!a.feita) {
					// a janela de cada arena conta do nascer da criatura dela
					this.passo(a, agora, a.nasceu < 0 ? 0 : agora - a.nasceu);
					todas &= a.feita;
				}
			}
			if (todas || tiques >= this.config.janelaS() * 20L + TETO_DA_RODADA) {
				this.fecharRodada(agora);
			}
		}

		void comecarRodada(long agora) {
			this.rodada++;
			this.dia++;
			this.level.setDayTime(this.dia * JanelaDaNoite.DIA + RELOGIO_DA_RODADA);
			TesteDoDiretor.esquecerRelogio(this.level);
			this.relogioAntes = this.level.getDayTime();
			this.inicioDaRodada = agora;
			for (Arena a : this.arenas) {
				this.prepararArena(a);
			}
			DevilsDenDev.LOGGER.info("[calibracao] a rodada {} de {} começou ({} arenas)", this.rodada, this.config.rodadas(), this.arenas.size());
		}

		void prepararArena(Arena a) {
			a.feita = false;
			a.desfecho = null;
			a.criatura = null;
			a.nasceu = -1;
			a.morreu = -1;
			a.contato = -1;
			a.brecha = -1;
			a.distNascer = -1;
			a.distMin = Double.MAX_VALUE;
			a.atordoamentos = 0;
			a.fogos = 0;
			a.espadadas = 0;
			a.proximoGolpe = 0;
			a.proximoFogo = 0;
			a.faseAntes = null;
			a.tentativas = 0;
			a.esperas = 0;
			a.lugar = null;
			a.golpesNoFim = 0;
			a.danoNoFim = 0F;
			a.curadoNoFim = 0F;
			a.sorte = RandomSource.create(Genomas.mistura(0xA1FA_0580L ^ ((long) this.rodada << 32) ^ ((long) a.politica.ordinal() << 20)
					^ ((long) a.saber << 12) ^ a.indice));
			a.olhar = a.sorte.nextFloat() * 360.0F - 180.0F;
			if (a.politica == Politica.ENCAIXOTADO) {
				this.porCaixa(a);
			}
			ServerPlayer j = GameTestsV0.jogadorEmSobrevivencia(this.ajudante);
			j.moveTo(a.centro.getX() + 0.5, a.centro.getY(), a.centro.getZ() + 0.5, a.olhar, 0.0F);
			j.setYHeadRot(a.olhar);
			j.yHeadRotO = a.olhar;
			this.level.getChunkSource().move(j);
			j.getInventory().clearContent();
			if (a.politica == Politica.LUTADOR) {
				j.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
			} else if (a.politica == Politica.TOCHA) {
				j.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.TORCH, 16));
				j.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.FLINT_AND_STEEL));
			}
			a.jogador = j;
			DiretorDaNoite.definirDegrau(this.level, j, a.linha.noite());
			TesteDoDiretor.abrirNoite(this.level, j);
		}

		/** A caixa de pedregulho posto (3 × 3 × 3 em volta da célula do jogador), com a marca do posto em cada bloco (a V4 rói só o posto). */
		void porCaixa(Arena a) {
			a.caixa.clear();
			for (int dy = 0; dy <= 2; dy++) {
				for (int dx = -1; dx <= 1; dx++) {
					for (int dz = -1; dz <= 1; dz++) {
						if (dx == 0 && dz == 0 && dy < 2) {
							this.level.setBlock(a.centro.offset(0, dy, 0), Blocks.AIR.defaultBlockState(), 3);
							continue;
						}
						BlockPos p = a.centro.offset(dx, dy, dz);
						this.level.setBlock(p, Blocks.COBBLESTONE.defaultBlockState(), 3);
						MarcaDoPosto.marcar(this.level, p, Blocks.COBBLESTONE);
						a.caixa.add(p.immutable());
					}
				}
			}
		}

		void passo(Arena a, long agora, long tiques) {
			ServerPlayer j = a.jogador;
			if (a.criatura == null) {
				this.nascer(a, agora);
				if (a.criatura == null) {
					return;
				}
			}
			CriaturaDoVirus c = a.criatura;
			// a 1ª morte virtual acaba a caçada desta arena
			ModoDeMedida.DoJogador d = ModoDeMedida.doJogador(j.getUUID());
			if (d != null && d.mortesVirtuais > 0) {
				a.morreu = d.ultimaMorte;
				a.desfecho = Desfecho.MORREU;
				this.acabarArena(a, d);
				return;
			}
			if (c.isRemoved()) {
				// saiu do mundo (o enterrar e voltar da V4 tira e devolve a MESMA entidade; o recolher do diretor tira de vez): a do diretor de agora
				List<CriaturaDoVirus> l = TesteDoDiretor.criaturasDe(this.level, j.getUUID());
				if (!l.isEmpty()) {
					a.criatura = l.get(0);
					c = a.criatura;
				}
			}
			Fase f = c.fase();
			if (a.faseAntes != null && f != a.faseAntes && (f == Fase.ATORDOADA || f == Fase.FUGINDO)) {
				a.atordoamentos++;
			}
			a.faseAntes = f;
			double dist = c.isRemoved() ? Double.MAX_VALUE : c.distanceTo(j);
			if (!c.isRemoved() && f != Fase.SUMIDA) {
				a.distMin = Math.min(a.distMin, dist);
				if (a.contato < 0 && dist < 16.0) {
					a.contato = agora;
				}
			}
			if (a.politica == Politica.ENCAIXOTADO && a.brecha < 0) {
				for (BlockPos p : a.caixa) {
					if (!this.level.getBlockState(p).is(Blocks.COBBLESTONE)) {
						a.brecha = agora;
						break;
					}
				}
			}
			boolean ativa = !c.isRemoved() && f != Fase.SUMIDA && f != Fase.ENTERRANDO && f != Fase.EMERGINDO;
			boolean caida = f == Fase.ATORDOADA || f == Fase.LEVANTANDO || f == Fase.FUGINDO || f == Fase.ENTERRANDO || f == Fase.SUMIDA;
			switch (a.politica) {
				case PARADO, ENCAIXOTADO -> {
				}
				case CORREDOR -> {
					if (ativa && dist <= a.linha.alerta()) {
						this.fugir(a, j, c.position(), true);
					} else if (ativa && dist < a.linha.alerta() + PARA_A - CORRE_A && j.isSprinting()) {
						this.fugir(a, j, c.position(), true);
					} else {
						j.setSprinting(false);
					}
				}
				case LUTADOR -> {
					if (caida && !c.isRemoved() && dist < PARA_A) {
						this.fugir(a, j, c.position(), true);
					} else {
						j.setSprinting(false);
						if (ativa) {
							this.olharPara(j, c);
							if (dist <= ESPADA_ALCANCE && agora >= a.proximoGolpe && f != Fase.SUMIDA) {
								a.proximoGolpe = agora + ESPADA_A_CADA;
								if (c.hurt(this.level.damageSources().playerAttack(j), ESPADA)) {
									a.espadadas++;
									c.knockback(0.4, Mth.sin(j.getYRot() * Mth.DEG_TO_RAD), -Mth.cos(j.getYRot() * Mth.DEG_TO_RAD));
								}
							}
						}
					}
				}
				case TOCHA -> {
					if (ativa && dist <= a.linha.alerta()) {
						this.olharPara(j, c);
						if (dist <= FOGO_ALCANCE && agora >= a.proximoFogo && this.naFrente(j, c, 50.0)) {
							a.proximoFogo = agora + FOGO_A_CADA;
							BlockPos pe = c.blockPosition();
							if (this.level.isEmptyBlock(pe) && BaseFireBlock.canBePlacedAt(this.level, pe, Direction.UP)) {
								this.level.setBlock(pe, BaseFireBlock.getState(this.level, pe), 11);
								a.fogos++;
							}
						}
					}
				}
			}
			// o jogador sintético não tica sozinho: a fome anda por aqui (a cura do dano virtual é do modo)
			j.getFoodData().tick(j);
			if (tiques >= this.config.janelaS() * 20L) {
				a.desfecho = Desfecho.SOBREVIVEU;
				this.acabarArena(a, d);
			}
		}

		/** A caçada da arena acabou: as contas do modo ficam como estavam AGORA (depois da morte virtual, a graça do diretor a enterra). */
		void acabarArena(Arena a, ModoDeMedida.DoJogador d) {
			a.feita = true;
			if (d != null) {
				a.golpesNoFim = d.golpes;
				a.sustosNoFim = d.sustos;
				a.danoNoFim = d.danoTotal;
				a.curadoNoFim = d.curado;
			}
		}

		void nascer(Arena a, long agora) {
			ServerPlayer j = a.jogador;
			if (a.tentativas >= TENTATIVAS || a.esperas >= ESPERA_DOS_CHUNKS) {
				a.desfecho = Desfecho.SEM_CRIATURA;
				a.feita = true;
				return;
			}
			if (a.lugar == null) {
				double d = 24.0 + a.sorte.nextDouble() * 40.0;
				float ang = a.olhar + 180.0F + (a.sorte.nextFloat() * 180.0F - 90.0F);
				double x = a.centro.getX() + 0.5 - Mth.sin(ang * Mth.DEG_TO_RAD) * d;
				double z = a.centro.getZ() + 0.5 + Mth.cos(ang * Mth.DEG_TO_RAD) * d;
				int bx = Mth.floor(x);
				int bz = Mth.floor(z);
				a.lugar = new BlockPos(bx, this.level.getHeight(Heightmap.Types.MOTION_BLOCKING, bx, bz), bz);
			}
			// o lugar e o jogador em chunks que tiquetam (o diretor só põe em chunk que tica; antes disso, a criatura ficaria parada e o
			// EstadoDaNoite não a acharia)
			if (!this.level.isPositionEntityTicking(a.lugar) || !this.level.isPositionEntityTicking(j.blockPosition())) {
				a.esperas++;
				return;
			}
			a.tentativas++;
			CriaturaDoVirus c = TesteDoDiretor.porCacadora(this.level, j, a.lugar);
			if (c == null) {
				a.lugar = null;
				return;
			}
			if (a.saber > 0) {
				// a variante: ela nasce só com a região (a R blocos dele, ao acaso), na PROCURA, como a pista dosada do diretor
				double pa = a.sorte.nextDouble() * Math.PI * 2.0;
				BlockPos pista = new BlockPos(Mth.floor(j.getX() + Math.cos(pa) * a.saber), a.centro.getY(), Mth.floor(j.getZ() + Math.sin(pa) * a.saber));
				c.setTarget(null);
				c.ordenar(Ordem.PROCURAR);
				c.darPista(pista);
			}
			a.criatura = c;
			a.nasceu = agora;
			a.distNascer = c.distanceTo(j);
		}

		/** Corre (ou anda, com a fome em 6 ou menos) para longe do ponto, dentro do círculo da arena: na borda, ao longo dela. */
		void fugir(Arena a, ServerPlayer j, Vec3 de, boolean correr) {
			Vec3 aqui = j.position();
			Vec3 longe = new Vec3(aqui.x - de.x, 0.0, aqui.z - de.z);
			if (longe.lengthSqr() < 1.0E-4) {
				longe = new Vec3(Mth.sin(-a.olhar * Mth.DEG_TO_RAD), 0.0, Mth.cos(a.olhar * Mth.DEG_TO_RAD));
			}
			longe = longe.normalize();
			Vec3 doCentro = new Vec3(aqui.x - (a.centro.getX() + 0.5), 0.0, aqui.z - (a.centro.getZ() + 0.5));
			if (doCentro.length() > CIRCULO - 2.0 && longe.dot(doCentro.normalize()) > 0.0) {
				// na borda: a tangente do lado que mais se afasta dela
				Vec3 radial = doCentro.normalize();
				Vec3 t1 = new Vec3(-radial.z, 0.0, radial.x);
				Vec3 t2 = t1.scale(-1.0);
				Vec3 t = t1.dot(longe) >= t2.dot(longe) ? t1 : t2;
				longe = t.scale(0.85).add(radial.scale(-0.15)).normalize();
			}
			boolean pode = correr && j.getFoodData().getFoodLevel() > 6;
			double passo = pode ? CORRER : ANDAR;
			j.setSprinting(pode);
			float yaw = (float) (Mth.atan2(longe.z, longe.x) * Mth.RAD_TO_DEG) - 90.0F;
			j.setYRot(yaw);
			j.setYHeadRot(yaw);
			j.yHeadRotO = yaw;
			j.setXRot(0.0F);
			Vec3 antes = j.position();
			j.move(MoverType.SELF, new Vec3(longe.x * passo, -0.08, longe.z * passo));
			double andou = j.position().subtract(antes).horizontalDistance();
			if (pode && andou > 0.0) {
				j.causeFoodExhaustion((float) (0.1 * andou));
			}
			this.level.getChunkSource().move(j);
		}

		void olharPara(ServerPlayer j, CriaturaDoVirus c) {
			double dx = c.getX() - j.getX();
			double dz = c.getZ() - j.getZ();
			double dy = c.getY() + c.getBbHeight() * 0.5 - j.getEyeY();
			float yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
			float pitch = (float) -(Mth.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * Mth.RAD_TO_DEG);
			j.setYRot(yaw);
			j.setYHeadRot(yaw);
			j.yHeadRotO = yaw;
			j.setXRot(pitch);
		}

		boolean naFrente(ServerPlayer j, CriaturaDoVirus c, double graus) {
			Vec3 olho = j.getViewVector(1.0F).multiply(1.0, 0.0, 1.0).normalize();
			Vec3 ate = c.position().subtract(j.position()).multiply(1.0, 0.0, 1.0).normalize();
			return olho.dot(ate) >= Math.cos(Math.toRadians(graus));
		}

		void fecharRodada(long agora) {
			StringBuilder csv = new StringBuilder();
			for (Arena a : this.arenas) {
				if (a.desfecho == null) {
					a.desfecho = a.criatura == null ? Desfecho.SEM_CRIATURA : Desfecho.SOBREVIVEU;
				}
				ServerPlayer j = a.jogador;
				ModoDeMedida.DoJogador d = ModoDeMedida.doJogador(j.getUUID());
				CriaturaDoVirus c = a.criatura;
				String plano = TesteDoDiretor.plano(this.level, j.getUUID());
				csv.append(String.format(Locale.ROOT, "%d,%s,%d,%d,%d,%d,%d,%s,%.3f,%.3f,%.1f,%s,%s,%s,%s,%d,%.1f,%.1f,%d,%d,%d,%s,%d,\"%s\",%d%n",
						this.rodada, a.linha.nome().replace(' ', '_'), a.saber, a.indice, a.linha.noite(), c == null ? 0L : c.getSemente(),
						c == null ? 0L : Assinaturas.de(c.genoma()), c == null ? "-" : c.jeito().name(), c == null ? 0.0 : c.genoma().escala(),
						c == null ? 0.0 : c.genoma().velocidade(), a.distNascer, a.desfecho, segundos(a.morreu, a.nasceu), segundos(a.contato, a.nasceu),
						a.distMin == Double.MAX_VALUE ? "" : String.format(Locale.ROOT, "%.1f", a.distMin), a.feita ? a.golpesNoFim : d == null ? 0 : d.golpes,
						a.feita ? a.danoNoFim : d == null ? 0F : d.danoTotal, a.feita ? a.curadoNoFim : d == null ? 0F : d.curado, a.atordoamentos, a.fogos,
						a.espadadas, segundos(a.brecha, a.nasceu),
						j.getFoodData().getFoodLevel(), plano == null ? "" : plano.replace('"', '\''),
						a.feita ? a.sustosNoFim : d == null ? 0 : d.sustos));
				String k = a.linha.nome();
				int[] conta = this.contas.computeIfAbsent(k, x -> new int[3]);
				conta[a.desfecho.ordinal()]++;
				// a limpeza: as criaturas dele, o estado no diretor e no modo, o jogador
				for (CriaturaDoVirus x : TesteDoDiretor.criaturasDe(this.level, j.getUUID())) {
					x.discard();
				}
				if (c != null && !c.isRemoved()) {
					c.discard();
				}
				TesteDoDiretor.esquecer(this.level, j.getUUID());
				ModoDeMedida.esquecer(j.getUUID());
				if (!j.isRemoved()) {
					GameTestsV0.remover(this.ajudante, j);
				}
				a.jogador = null;
			}
			try {
				Files.writeString(this.pasta.resolve("cacadas.csv"), csv.toString(), StandardCharsets.UTF_8, StandardOpenOption.APPEND);
			} catch (IOException e) {
				DevilsDenDev.LOGGER.warn("[calibracao] o CSV não gravou: {}", e.toString());
			}
			StringBuilder resumo = new StringBuilder();
			for (Map.Entry<String, int[]> e : this.contas.entrySet()) {
				int[] v = e.getValue();
				int n = v[0] + v[1];
				resumo.append(String.format(Locale.ROOT, " %s: %d de %d morreram (%.0f%%)%s;", e.getKey(), v[0], n, n == 0 ? 0.0 : 100.0 * v[0] / n,
						v[2] > 0 ? ", " + v[2] + " sem criatura" : ""));
			}
			DevilsDenDev.LOGGER.info("[calibracao] a rodada {} fechou em {} tiques:{}", this.rodada, agora - this.inicioDaRodada, resumo);
			this.inicioDaRodada = -1;
			if (this.rodada >= this.config.rodadas()) {
				this.acabar();
			}
		}

		void acabar() {
			this.acabou = true;
			for (Arena a : this.arenas) {
				for (BlockPos p : a.caixa) {
					this.level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
					MarcaDoPosto.desmarcar(this.level, p);
				}
			}
			this.desligarTudo();
			DevilsDenDev.LOGGER.info("[calibracao] ACABOU: {} rodadas; {}", this.rodada, this.contas.keySet());
			this.ajudante.succeed();
		}

		static String segundos(long fim, long inicio) {
			return fim < 0 || inicio < 0 ? "" : String.format(Locale.ROOT, "%.1f", (fim - inicio) / 20.0);
		}
	}
}
