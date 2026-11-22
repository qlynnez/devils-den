package com.devilsden.dev.gametest;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.jetbrains.annotations.Nullable;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.entidade.EventosDaCriatura;
import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.genoma.Genoma;
import com.devilsden.criaturas.genoma.Genomas;
import com.devilsden.criaturas.genoma.Marcas;
import com.devilsden.criaturas.goals.abrigo.EstadoDoAbrigo;
import com.devilsden.criaturas.goals.abrigo.Fogueiras;
import com.devilsden.criaturas.goals.abrigo.LugaresDeSair;
import com.devilsden.criaturas.goals.abrigo.MetasDoAbrigo;
import com.devilsden.criaturas.goals.abrigo.PlanoDaBrecha;
import com.devilsden.criaturas.goals.abrigo.PonteDaEntidade;
import com.devilsden.criaturas.goals.caca.JeitoDaCaca;
import com.devilsden.criaturas.navegacao.AvaliadorDaCriatura;
import com.devilsden.criaturas.navegacao.CustosDoCaminho;
import com.devilsden.criaturas.navegacao.FontesDeCalor;
import com.devilsden.criaturas.navegacao.NavegacaoDaCriatura;
import com.devilsden.criaturas.percepcao.Percepcao;
import com.devilsden.ruinas.BlocosDa4R;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.phys.Vec3;

/**
 * AS CORRIDAS E AS PORTAS DO ABRIGO (a V4, pacote 2; os pedidos do integrador de 21 e 22/11/2026). Cada teste num lote próprio (a criatura
 * caça qualquer jogador perto dela), com os ajudantes da {@code GameTestsV4Abrigo} e da V0 (a criatura e o jogador de teste saem do mundo
 * quando o teste acaba, por qualquer caminho: o {@code GameTestsV0.soDoTeste}). Roda no trem, depois do build, com a linha
 * {@code --gametest GameTestsV4Corrida:GameTestsV4Abrigo} do expresso; no cliente de teste, pelo {@code /test runall GameTestsV4Corrida} (o
 * roteiro {@code alpha-aa-v4p2e}). A falha dos testes do roer mostra cada olhada do {@code RoerOAbrigo.canUse} (as {@link Olhadas}: o
 * {@code estado.motivo} do diagnóstico, o tique e onde ela estava).
 * <ul>
 * <li><b>A olhada</b> (21/11/2026, as quedas só no cliente): o {@link #aEscaladoraNaParedeSemOPontoRoi} põe a escaladora da queda do cliente
 * (a {@code 4a02}: a largura 0,89, 0,99 até 22/11/2026; a altura 1,43) a 1 bloco do chão, encostada na parede do cômodo do teste da brecha,
 * SEM velocidade (a navegação que nunca achou caminho anda a 0): ela cai, pousa por volta do tique 6 e planeja no chão. A 1ª olhada (no tique
 * 1) é sempre sem o ponto (o {@code super.tick()} vem antes do {@code caca().tique()}) e no ar. O teste exige o plano até 3 tiques depois de
 * ela pisar (a olhada sem o ponto e a no ar não gastam a vaga de 20 tiques) e em até 3 s.</li>
 * <li><b>A presa no beiral</b>: o {@link #aEscaladoraPresaSobOBeiralRoi} a põe na altura da presa (a cabeça a 0,01 do beiral, y ≈ 1,56) COM a
 * velocidade de quem já andou: ela cai até ~1,18, a subida empurrada a devolve ao beiral, e ela fica presa (fora do chão, batendo em cima) e
 * rói a parede de lá, sem pisar e sem a saída de emergência. O {@link #aEscaladoraPresaNaoFicaPenduradaPeloTampao}: as paredes geradas e só o
 * telhado posto; presa, ela não planeja o tampão pela altura que tem na parede (ficava pendurada a noite toda): cava, ou sai.</li>
 * <li><b>A fogueira e o cavar</b>: o {@link #aFogueiraQueApagaNaoArmaOCavar} (a fogueira que apaga logo depois de uma olhada sem plano não
 * arma o cavar), o {@link #oBuracoComFogueiraForaDoPontoElaCava} (a fogueira que não fecha nada não segura o cavar), o
 * {@link #aPortaGuardadaPeloFogoNaoArmaOCavar} (a única brecha posta fechada pelo calor, longe dos dois: não cava) e o
 * {@link #aFogueiraAlemDoJogadorFicaNaLista} (a fogueira 4 blocos além dele, a menos de 12 dela: a saída do cavar nunca no raio; ela presa
 * numa gaiola de pedra gerada, para a lista não se refazer em volta de um lugar mais perto dele).</li>
 * <li><b>A porta aberta</b> (a 7ª onda, o item 1): a porta de madeira aberta (a forçada por ela na N2 e a deixada pelo jogador) e o alçapão
 * aberto como porta deixam passar TODA largura (de 0,63 à máxima, o {@code Genoma.LARGURA_MAXIMA}): ela entra no cômodo em até 10 s. MEDIDO
 * na rodada no cliente do a12e09d5 (22/11/2026 03:47, antes do conserto): a porta deixada aberta não deixou passar NENHUMA largura (0,63,
 * 0,70, 0,81, 0,89 e 0,99: presa no vão, a saída de emergência a levou), o alçapão aberto também não (0,99), e a forçada deixou passar só as
 * largas (0,81, 0,89 e 0,99, em ~81 tiques; 0,63 e 0,70 presas): o limiar da porta que ela não encosta antes de abrir fica abaixo da menor
 * largura (0,63; a conta: 13/16 do vão com ela no meio, 0,625). A 0,99, a largura máxima de então, não passava nem no VÃO SEM PORTA (vermelho
 * nas rodadas de 04:30 e 04:43: presa na boca do vão, 0,005 de folga de cada lado, e a saída de emergência a levava aos 40 tiques; a 0,89
 * passou em ~49 tiques): o limite do vão de 1 bloco, não da folha. A decisão do integrador (22/11/2026 ~05:38): o {@code
 * Genoma.LARGURA_MAXIMA} a 0,89, a maior medida passando no vão; os testes da largura máxima ({@link #oVaoSemPortaDeixaPassarALarguraMaxima},
 * a porta deixada aberta, a forçada e o alçapão) usam a constante.</li>
 * <li><b>O gancho do levantar</b>: o {@link #oLevantarSaiPeloGancho} (o evento 103 também pelo {@code emitir}, com o tique guardado).</li>
 * </ul>
 */
public class GameTestsV4Corrida implements FabricGameTest {
	private static final BlockState PEDREGULHO = Blocks.COBBLESTONE.defaultBlockState();
	private static final BlockState TERRA = Blocks.DIRT.defaultBlockState();
	private static final BlockState PEDRA = Blocks.STONE.defaultBlockState();
	/**
	 * A escaladora da queda do cliente (o {@code aBrechaNoComodoDePedregulho}, 21/11/2026 17:23): a largura 0,89 (a máxima; 0,99 até
	 * 22/11/2026), a altura 1,43.
	 */
	static final long ESCALADORA = 0x4A02L;
	/** O tempo de cada teste (15 s): no trem, a escaladora do teste da brecha planeja em ~1 s. */
	static final int TEMPO = 300;
	/**
	 * O teto do plano da escaladora no cômodo sem beiral (o pedido do integrador, 21/11/2026 22:2x): em até 3 s. Com a olhada "no ar" gastando a
	 * vaga de 20 tiques, o plano vinha por volta do tique 120 (as rodadas no cliente de 21/11/2026 22:08 e 22:13).
	 */
	static final int PLANO_ATE = 60;
	/** Depois do 1º tique no chão, o plano em até 3 tiques (a próxima olhada das metas: nem a olhada sem o ponto nem a no ar gastam a vaga). */
	static final int PLANO_DEPOIS_DE_PISAR = 3;
	/** A porta aberta: ela dentro do cômodo em até 10 s. */
	static final int DENTRO_EM = 200;

	/**
	 * As OLHADAS do {@code RoerOAbrigo.canUse}: cada {@code estado.motivo} novo (o objeto, não o texto: cada saída escreve um) é uma olhada;
	 * o motivo vazio é o plano. Guarda a 1ª, as 12 primeiras e o 1º plano, com o tique e onde ela estava (no chão, na parede, presa, no ar), e o
	 * 1º tique dela no chão.
	 */
	static final class Olhadas {
		private final GameTestHelper a;
		private final CriaturaDoVirus c;
		private final EstadoDoAbrigo e;
		final long t0;
		private final List<String> linhas = new ArrayList<>();
		private String ultimo;
		int quantas;
		/** As olhadas com ela na parede (fora do chão, escalando). */
		int naParede;
		/** As olhadas com ela PRESA na parede (a conta do {@code MetasDoAbrigo.presaNaParede}: e batendo em cima). */
		int presas;
		/** As olhadas na parede que saíram pelo "no ar" (a caçada alcança, na dúvida). */
		int noArNaParede;
		@Nullable
		String primeira;
		boolean planejou;
		/** O tique do 1º plano (-1: nenhum ainda). */
		long tPlano = -1;
		/** O 1º tique dela no chão (-1: nenhum ainda). */
		long tChao = -1;
		/**
		 * O estado dela no fim do tique ANTERIOR (no chão, na parede, presa, a altura): o que a olhada deste tique viu. O roer olha no passo da
		 * IA, antes do movimento do tique (o {@code LivingEntity.aiStep}: o {@code serverAiStep} antes do {@code travel}), e a marca ESCALANDO
		 * se põe depois dele (o {@code CriaturaDoVirus.tick}); o teste lê depois do tique inteiro. Antes, a olhada se classificava pelo estado
		 * depois do movimento: a do t9 da rodada de 22/11/2026 07:05 planejou com ela presa (o jogo a viu presa: senão diria "a caçada
		 * alcança"), e o teste a leu "no ar" (y 1,57), já solta pelo movimento do mesmo tique (a 8ª onda).
		 */
		private boolean antesNoChao;
		private boolean antesNaParede;
		private boolean antesPresa;
		private double antesY;
		private boolean temAntes;

		Olhadas(GameTestHelper a, CriaturaDoVirus c, EstadoDoAbrigo e) {
			this.a = a;
			this.c = c;
			this.e = e;
			this.t0 = a.getLevel().getGameTime();
			this.ultimo = e.motivo();
		}

		/** Ela presa na parede: fora do chão, batendo em cima, o gene e a marca ESCALANDO (a conta do {@code MetasDoAbrigo.presaNaParede}). */
		boolean presa() {
			return !this.c.onGround() && this.c.verticalCollision && this.c.genoma().escalador() && Marcas.tem(this.c.marcas(), Marcas.ESCALANDO);
		}

		/**
		 * Um tique do teste (chamado em todo tique): o 1º chão, e a olhada nova, se houve (true: houve), com o estado que ela viu (o fim do
		 * tique anterior; no 1º tique, o de agora).
		 */
		boolean ver() {
			long t = this.a.getLevel().getGameTime() - this.t0;
			boolean chaoAgora = this.c.onGround();
			if (this.tChao < 0 && chaoAgora) {
				this.tChao = t;
			}
			boolean paredeAgora = !chaoAgora && this.c.onClimbable();
			boolean presaAgora = this.presa();
			double yAgora = this.c.getY() - this.a.absolutePos(BlockPos.ZERO).getY();
			boolean noChao = this.temAntes ? this.antesNoChao : chaoAgora;
			boolean parede = this.temAntes ? this.antesNaParede : paredeAgora;
			boolean presa = this.temAntes ? this.antesPresa : presaAgora;
			double y = this.temAntes ? this.antesY : yAgora;
			this.antesNoChao = chaoAgora;
			this.antesNaParede = paredeAgora;
			this.antesPresa = presaAgora;
			this.antesY = yAgora;
			this.temAntes = true;
			String m = this.e.motivo();
			if (m == this.ultimo) {
				return false;
			}
			this.ultimo = m;
			this.quantas++;
			if (parede) {
				this.naParede++;
			}
			if (presa) {
				this.presas++;
			}
			boolean primeiroPlano = false;
			if (m.isEmpty()) {
				primeiroPlano = !this.planejou;
				this.planejou = true;
				if (this.tPlano < 0) {
					this.tPlano = t;
				}
			} else if (parede && m.contains("no ar")) {
				this.noArNaParede++;
			}
			if (this.primeira == null) {
				this.primeira = m;
			}
			if (this.linhas.size() < 12 || primeiroPlano) {
				this.linhas.add(String.format(Locale.ROOT, "t%d %s (%s, y %.2f)", t, m.isEmpty() ? "o PLANO" : m,
						noChao ? "no chão" : presa ? "presa" : parede ? "na parede" : "no ar", y));
			}
			return true;
		}

		@Override
		public String toString() {
			return String.format(Locale.ROOT, "%d olhadas (%d na parede, %d presa, %d no ar na parede; o 1º chão no tique %d, o 1º plano no %d): %s%s",
					this.quantas, this.naParede, this.presas, this.noArNaParede, this.tChao, this.tPlano, String.join("; ", this.linhas),
					this.quantas > this.linhas.size() ? String.format(Locale.ROOT, " (+%d fora da lista)", this.quantas - this.linhas.size()) : "");
		}
	}

	// ---------------------------------------------------------------- os ajudantes

	/**
	 * A escaladora encostada na face de fora da parede (a face em {@code zFace}, ela ao sul dela, olhando para o norte), no ar a {@code y}
	 * do chão, na noite N, a 0,02 bloco da face. Sem velocidade: a navegação que nunca achou caminho anda a 0, e no ar ela cai.
	 */
	static CriaturaDoVirus naParede(GameTestHelper a, double x, double y, double zFace, long semente, int noite) {
		CriaturaDoVirus c = GameTestsV0.criatura(a, new BlockPos((int) Math.floor(x), 0, (int) Math.floor(zFace) + 1), semente);
		BlockPos o = a.absolutePos(BlockPos.ZERO);
		c.moveTo(o.getX() + x, o.getY() + y, o.getZ() + zFace + c.getBbWidth() / 2.0 + 0.02, 180.0F, 0.0F);
		c.setYHeadRot(180.0F);
		PonteDaEntidade.definirNoite(c, noite);
		GameTestsV4Abrigo.medida(String.format(Locale.ROOT, "a criatura %x: a largura %.2f, a altura %.2f, escala %b (na parede)", semente,
				c.getBbWidth(), c.getBbHeight(), c.genoma().escalador()));
		return c;
	}

	/**
	 * A escaladora na ALTURA DA PRESA debaixo do beiral (o y 3): a cabeça a 0,01 bloco dele, encostada na parede, com a velocidade de quem já
	 * andou (sem ela, no ar, a navegação que nunca achou caminho anda a 0 e ela cai: a rodada no cliente de 22/11/2026 01:04).
	 */
	static CriaturaDoVirus presaNoBeiral(GameTestHelper a, double x, double zFace, long semente, int noite) {
		CriaturaDoVirus c = naParede(a, x, 1.0, zFace, semente, noite);
		c.moveTo(c.getX(), a.absolutePos(BlockPos.ZERO).getY() + 3.0 - c.getBbHeight() - 0.01, c.getZ(), 180.0F, 0.0F);
		c.getNavigation().setSpeedModifier(1.0);
		return c;
	}

	/**
	 * O abrigo fechado com BEIRAL em volta de (cx, 0, cz): o vão de (2 × meio - 1)² e 3 de altura, as paredes a {@code meio} do meio, e o
	 * telhado (o y 3) 1 bloco além delas em volta toda.
	 */
	static void abrigoComBeiral(GameTestHelper a, int cx, int cz, int meio, BlockState parede, boolean posto) {
		abrigoComBeiral(a, cx, cz, meio, parede, posto, posto);
	}

	/** O abrigo com beiral, com as paredes e o telhado postos (ou gerados) cada um por si. */
	static void abrigoComBeiral(GameTestHelper a, int cx, int cz, int meio, BlockState parede, boolean paredesPostas, boolean telhadoPosto) {
		for (int dx = -meio - 1; dx <= meio + 1; dx++) {
			for (int dz = -meio - 1; dz <= meio + 1; dz++) {
				GameTestsV4Abrigo.por(a, cx + dx, 3, cz + dz, parede, telhadoPosto);
				boolean dentro = Math.abs(dx) <= meio && Math.abs(dz) <= meio;
				boolean borda = Math.abs(dx) == meio || Math.abs(dz) == meio;
				for (int dy = 0; dy <= 2; dy++) {
					if (dentro && borda) {
						GameTestsV4Abrigo.por(a, cx + dx, dy, cz + dz, parede, paredesPostas);
					} else {
						a.setBlock(new BlockPos(cx + dx, dy, cz + dz), Blocks.AIR);
					}
				}
			}
		}
	}

	/**
	 * A 1ª semente de {@code base} em diante com a largura a ±0,012 da pedida, sem o gene de escalar (a porta, não a parede) e que não
	 * ESPREITA. O {@code JeitoDaCaca.QUE_ESPREITA}, no código, só age quando ela o percebe e é vista por ele a mais de 6 blocos, sem a
	 * presença estourada: recua, flanqueia e volta pelas costas ({@code MetaDaInvestida}, o RECUAR e o FLANQUEAR). O filtro é escolha do
	 * teste para a porta DEIXADA aberta e o vão, em que ele a vê pelo vão (olha para o sul, para a porta) e o recuo muda o tempo do teste. Não
	 * explica a queda da porta FORÇADA de 0,80: com a porta fechada, ele não a vê e o ramo não roda; ela caiu também com a 4a9a, que corre
	 * (22/11/2026, 08:34), e no commit só com os testes, sem causa achada (a 9ª onda: o teste sozinho no roteiro alpha-aa-v4p2i). As voltas
	 * pelo norte de 04:32 e 05:35 vinham da geometria (o caminho por fora também chegava; o {@link #aPortaAbertaDeixaPassar}). Só a 0,80 mudou
	 * de semente (a 4a5e, que espreita, passou à 4a9a, que corre, 0,79); a 0,63 (corre), a 0,70 (paciente) e a 0,89 (silenciosa) ficam.
	 */
	static long sementeDeLargura(long base, double largura) {
		for (long s = base; ; s++) {
			Genoma g = Genomas.sortear(s);
			if (Math.abs(g.largura() - largura) <= 0.012 && !g.escalador() && JeitoDaCaca.de(g) != JeitoDaCaca.QUE_ESPREITA) {
				return s;
			}
		}
	}

	/** A 1ª semente de {@code base} em diante com o raio da fogueira dado, sem o gene de escalar. */
	static long sementeDeRaio(long base, int raio) {
		for (long s = base; ; s++) {
			if (CustosDoCaminho.raioDaFogueira(s) == raio && !Genomas.sortear(s).escalador()) {
				return s;
			}
		}
	}

	/** Uma fogueira acesa no lugar relativo, com lenha para o teste todo. */
	static BlockPos fogueira(GameTestHelper a, int x, int y, int z) {
		a.setBlock(new BlockPos(x, y, z), Blocks.CAMPFIRE.defaultBlockState());
		BlockPos f = a.absolutePos(new BlockPos(x, y, z));
		Fogueiras.definirLenha(a.getLevel(), f, 5000);
		return f;
	}

	/**
	 * Ela DENTRO do cômodo de 3 × 3 do {@code GameTestsV4Abrigo.comodo(a, 4, 4, ...)} (as paredes em x e z 2 e 6): o meio dela no vão (x e z
	 * entre 3 e 6, além da face de dentro da parede sul) e no chão dele. Antes, só o z além da face de dentro (6): a saída de emergência que a
	 * levava para o norte do cômodo, por fora, contava como dentro (a cabine da rodada de 22/11/2026 07:06: "dentro no tique 158", a largura
	 * 0,89 no vão de 0,625, antes do conserto; a 8ª onda).
	 */
	static boolean dentroDoComodo(GameTestHelper a, CriaturaDoVirus c) {
		BlockPos o = a.absolutePos(BlockPos.ZERO);
		double x = c.getX() - o.getX();
		double y = c.getY() - o.getY();
		double z = c.getZ() - o.getZ();
		return x > 3.0 && x < 6.0 && z > 3.0 && z < 6.0 && y > -0.5 && y < 1.5;
	}

	/**
	 * Ela ALCANÇOU o jogador de teste DO VÃO: o golpe dela o acertou (o {@code getLastHurtByMob}: os golpes atordoam, e o pego pode não vir em
	 * 10 s) ou o pegou, com o alcance do golpe (o {@code MetaDaInvestida.ALCANCE_DO_GOLPE}, 2,2 de centro a centro, a linha do golpe livre) e o
	 * meio dela já além da face de fora da parede (z < 7: no bloco da porta, do alçapão ou do vão). É o que a regra pede (a Q17 e a V4E-01: a
	 * casa com a porta aberta não é zona segura; ela chega a ele): com ele no meio do cômodo, a 1,8 da soleira, ela o golpeia da soleira e não
	 * precisa entrar (o 24º trem, 22/11/2026 07:16: "ela em 4, 0, 6 (z 6.33)", e o jogador pego; no cliente, 07:50: "z 6.37", 200 tiques na
	 * soleira sem o pegar; às 05:41, ela entrou antes de golpeá-lo). Com a folha a segurá-la (o defeito da 7ª onda), a caixa de 0,89 não entrava
	 * no bloco da porta (a folha encostada deixa 0,8125): o meio dela ficava em z ≥ 7,445, a 2,9 dele, fora do golpe.
	 */
	static boolean alcancouDoVao(GameTestHelper a, CriaturaDoVirus c, ServerPlayer j) {
		return (j.isDeadOrDying() || j.getLastHurtByMob() == c) && c.getZ() - a.absolutePos(BlockPos.ZERO).getZ() < 7.0;
	}

	/** O lugar dela, relativo ao teste. */
	static BlockPos onde(GameTestHelper a, CriaturaDoVirus c) {
		return c.blockPosition().subtract(a.absolutePos(BlockPos.ZERO));
	}

	// ---------------------------------------------------------------- a olhada e a presa

	/**
	 * A ESCALADORA NA PAREDE, SEM O PONTO, NO CÔMODO DO TESTE DA BRECHA: o cômodo de pedregulho posto (o do {@code aBrechaNoComodoDePedregulho},
	 * sem beiral), na N2, o jogador no meio; ela posta a 1 bloco do chão, encostada na parede sul, sem velocidade: cai e pousa (por volta do tique
	 * 6). O plano tem de vir até {@link #PLANO_DEPOIS_DE_PISAR} tiques depois de ela pisar (fica vermelho se a olhada sem o ponto, ou a no ar,
	 * gastar a vaga de 20 tiques: a próxima só viria no tique 21 ou 23) e em até 3 s; a 1ª rachadura (onde for) nos 15 s.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_parede", timeoutTicks = TEMPO)
	public void aEscaladoraNaParedeSemOPontoRoi(GameTestHelper a) {
		GameTestsV4Abrigo.arena(a);
		GameTestsV4Abrigo.comodo(a, 4, 4, PEDREGULHO, true);
		ServerPlayer j = GameTestsV4Abrigo.jogador(a, 4.5, 0, 4.5);
		CriaturaDoVirus c = naParede(a, 4.5, 1.0, 7.0, ESCALADORA, 2);
		GameTestsV4Abrigo.aoFim(a, TEMPO, c, j);
		if (!c.genoma().escalador()) {
			GameTestsV4Abrigo.tirar(a, c, j);
			a.fail(String.format(Locale.ROOT, "a semente %x não escala mais (o genoma mudou): escolha outra escaladora", ESCALADORA));
		}
		GameTestsV4Abrigo.cacar(c, j);
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		Olhadas o = new Olhadas(a, c, e);
		boolean[] acabou = new boolean[1];
		a.onEachTick(() -> {
			if (acabou[0]) {
				return;
			}
			o.ver();
			long t = a.getLevel().getGameTime() - o.t0;
			String m = null;
			if (!o.planejou && o.tChao >= 0 && t > o.tChao + PLANO_DEPOIS_DE_PISAR) {
				m = "ela pisou no tique " + o.tChao + " e não planejou até " + PLANO_DEPOIS_DE_PISAR + " tiques depois (a olhada gastou a vaga?); " + o;
			} else if (!o.planejou && t > PLANO_ATE) {
				m = "a escaladora não planejou em 3 s; " + o;
			}
			if (m != null) {
				acabou[0] = true;
				GameTestsV4Abrigo.tirar(a, c, j);
				a.fail(m);
			}
		});
		a.succeedWhen(() -> {
			a.assertTrue(!e.rachadasOnde.isEmpty(), "a escaladora não começou a roer (nenhuma rachadura); " + o);
			a.assertTrue(o.primeira != null && o.primeira.startsWith("sem ponto"),
					"o cenário não aconteceu: a 1ª olhada não foi sem o ponto (" + o.primeira + "); " + o);
			a.assertTrue(o.tPlano >= 0 && o.tPlano <= PLANO_ATE, "o 1º plano depois de 3 s: no tique " + o.tPlano + "; " + o);
			a.assertTrue(o.tChao >= 0 && o.tPlano <= o.tChao + PLANO_DEPOIS_DE_PISAR, "o plano no tique " + o.tPlano + ", e ela pisou no " + o.tChao + "; " + o);
			BlockPos r = e.rachadasOnde.get(0);
			GameTestsV4Abrigo.medida(String.format(Locale.ROOT, "a escaladora sem o ponto, no cômodo: pisou no tique %d, o plano no %d, a 1ª rachadura no %d, em %s; %s",
					o.tChao, o.tPlano, e.primeiraRachadura - o.t0, r.toShortString(), o));
			GameTestsV4Abrigo.tirar(a, c, j);
		});
	}

	/**
	 * A ESCALADORA PRESA SOB O BEIRAL: o abrigo fechado de pedregulho posto com beiral (o vão de 5 × 5 e 3 de altura), na N2, o jogador no
	 * meio; ela posta na altura da presa ({@link #presaNoBeiral}): quem a segura é a subida empurrada, o beiral só a barra em cima. Ela tem de
	 * começar a roer (a 1ª rachadura) nos 15 s, SEM a saída de emergência antes, e com uma olhada PRESA (fora do chão e batendo em cima).
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_beiral", timeoutTicks = TEMPO)
	public void aEscaladoraPresaSobOBeiralRoi(GameTestHelper a) {
		GameTestsV4Abrigo.arena(a);
		abrigoComBeiral(a, 5, 5, 3, PEDREGULHO, true);
		ServerPlayer j = GameTestsV4Abrigo.jogador(a, 5.5, 0, 5.5);
		CriaturaDoVirus c = presaNoBeiral(a, 5.5, 9.0, ESCALADORA, 2);
		GameTestsV4Abrigo.aoFim(a, TEMPO, c, j);
		if (!c.genoma().escalador()) {
			GameTestsV4Abrigo.tirar(a, c, j);
			a.fail(String.format(Locale.ROOT, "a semente %x não escala mais (o genoma mudou): escolha outra escaladora", ESCALADORA));
		}
		GameTestsV4Abrigo.cacar(c, j);
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		Olhadas o = new Olhadas(a, c, e);
		boolean[] acabou = new boolean[1];
		a.onEachTick(() -> {
			if (acabou[0]) {
				return;
			}
			o.ver();
			if (e.saidas > 0 && e.rachadasOnde.isEmpty()) {
				acabou[0] = true;
				String m = String.format(Locale.ROOT, "presa na parede debaixo do beiral, ela não roeu: a saída de emergência a tirou de lá no tique %d; %s",
						a.getLevel().getGameTime() - o.t0, o);
				GameTestsV4Abrigo.tirar(a, c, j);
				a.fail(m);
			}
		});
		a.succeedWhen(() -> {
			a.assertTrue(!e.rachadasOnde.isEmpty(), "presa na parede debaixo do beiral, ela não começou a roer (nenhuma rachadura); " + o);
			a.assertTrue(o.presas >= 1, "o cenário não aconteceu: nenhuma olhada com ela presa (fora do chão e batendo em cima); " + o);
			BlockPos r = e.rachadasOnde.get(0);
			GameTestsV4Abrigo.medida(String.format(Locale.ROOT, "a escaladora presa sob o beiral: a 1ª rachadura no tique %d, em %s, saídas %d; %s",
					e.primeiraRachadura - o.t0, r.toShortString(), e.saidas, o));
			GameTestsV4Abrigo.tirar(a, c, j);
		});
	}

	/**
	 * A PRESA NÃO FICA PENDURADA PELO TAMPÃO (a 7ª onda, o item 2): o mesmo abrigo com beiral, mas com as paredes GERADAS (ela não as rói) e
	 * só o telhado posto, na N2; ela presa sob o beiral. Sem brecha nas paredes, o plano do tampão (o telhado em cima dele) não pode sair pela
	 * altura que ela tem na parede (ficava pendurada, roendo nada, a noite toda: sem cavar nem sair). Em 15 s ela cava ou sai.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_tampao", timeoutTicks = TEMPO)
	public void aEscaladoraPresaNaoFicaPenduradaPeloTampao(GameTestHelper a) {
		GameTestsV4Abrigo.arena(a);
		abrigoComBeiral(a, 5, 5, 3, PEDREGULHO, false, true);
		ServerPlayer j = GameTestsV4Abrigo.jogador(a, 5.5, 0, 5.5);
		CriaturaDoVirus c = presaNoBeiral(a, 5.5, 9.0, ESCALADORA, 2);
		GameTestsV4Abrigo.aoFim(a, TEMPO, c, j);
		GameTestsV4Abrigo.cacar(c, j);
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		Olhadas o = new Olhadas(a, c, e);
		a.onEachTick(o::ver);
		a.succeedWhen(() -> {
			a.assertTrue(e.cavadas >= 1 || e.saidas >= 1, "presa na parede, sem brecha nas paredes: ela não cavou nem saiu (cavadas " + e.cavadas
					+ ", saídas " + e.saidas + ", rachaduras " + e.rachadasOnde + "); " + o);
			a.assertTrue(o.presas >= 1, "o cenário não aconteceu: nenhuma olhada com ela presa; " + o);
			GameTestsV4Abrigo.medida(String.format(Locale.ROOT, "a presa sem brecha nas paredes: cavadas %d, saídas %d, no tique %d; %s", e.cavadas, e.saidas,
					a.getLevel().getGameTime() - o.t0, o));
			GameTestsV4Abrigo.tirar(a, c, j);
		});
	}

	// ---------------------------------------------------------------- a fogueira e o cavar

	/**
	 * A FOGUEIRA QUE APAGA NÃO ARMA O CAVAR (o 22º expresso, 22/11/2026): o cômodo de terra posta com a fogueira acesa no meio e o jogador ao
	 * lado dela, na N2, a {@code 4a05}. Logo depois da 2ª olhada do roer sem plano com a fogueira acesa, a fogueira apaga (o {@code LIT} falso e
	 * a lenha a 0) e a lista das fontes de calor da navegação dela se refaz na hora: o cavar olha em até 10 tiques, o roer só em 20. O sem plano
	 * PELO CALOR (o plano sai com o calor desligado) não arma o cavar: nenhuma cavada, e ela rói a parede.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_fogueira", timeoutTicks = TEMPO)
	public void aFogueiraQueApagaNaoArmaOCavar(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		GameTestsV4Abrigo.arena(a);
		GameTestsV4Abrigo.comodo(a, 4, 4, TERRA, true);
		BlockPos f = fogueira(a, 4, 0, 4);
		ServerPlayer j = GameTestsV4Abrigo.jogador(a, 4.5, 0, 3.5);
		CriaturaDoVirus c = GameTestsV4Abrigo.criatura(a, 4, 0, 12, 0x4A05L, 2);
		GameTestsV4Abrigo.aoFim(a, TEMPO, c, j);
		GameTestsV4Abrigo.cacar(c, j);
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		Olhadas o = new Olhadas(a, c, e);
		long[] apagou = {-1};
		int[] semPlano = {0};
		boolean[] acabou = new boolean[1];
		a.onEachTick(() -> {
			if (acabou[0]) {
				return;
			}
			boolean nova = o.ver();
			BlockState s = level.getBlockState(f);
			if (nova && apagou[0] < 0 && CampfireBlock.isLitCampfire(s) && e.motivo().startsWith("o caminho da brecha") && ++semPlano[0] >= 2) {
				// a 2ª olhada do roer sem plano, com a fogueira acesa: ela apaga agora, e a lista das fontes de calor da navegação dela se refaz
				level.setBlock(f, s.setValue(CampfireBlock.LIT, false), Block.UPDATE_ALL);
				Fogueiras.definirLenha(level, f, 0);
				AvaliadorDaCriatura av = NavegacaoDaCriatura.avaliador(c);
				if (av != null) {
					av.fontes().refazer(level, c.blockPosition(), NavegacaoDaCriatura.centroDoAlvo(c, null));
				}
				apagou[0] = level.getGameTime() - o.t0;
			}
			if (e.cavadas > 0) {
				acabou[0] = true;
				String m = String.format(Locale.ROOT, "a fogueira apagou no tique %d e ela CAVOU para dentro do cômodo de terra posta, no tique %d (a "
						+ "brecha posta existia: o sem plano pelo calor armou o cavar); %s", apagou[0], level.getGameTime() - o.t0, o);
				GameTestsV4Abrigo.tirar(a, c, j);
				a.fail(m);
			}
		});
		a.succeedWhen(() -> {
			a.assertTrue(apagou[0] >= 0, "o cenário não aconteceu: nenhuma olhada sem plano com a fogueira acesa; " + o);
			a.assertFalse(CampfireBlock.isLitCampfire(level.getBlockState(f)), "a fogueira ainda acesa");
			a.assertTrue(!e.rachadasOnde.isEmpty(), "a fogueira apagou no tique " + apagou[0] + " e ela não chegou à parede; " + o);
			a.assertTrue(e.cavadas == 0, "ela cavou " + e.cavadas + " vezes");
			GameTestsV4Abrigo.medida(String.format(Locale.ROOT, "a fogueira que apaga não arma o cavar: apagou no tique %d, a 1ª rachadura no "
					+ "tique %d, em %s; nenhuma cavada; %s", apagou[0], e.primeiraRachadura - o.t0, e.rachadasOnde.get(0).toShortString(), o));
			GameTestsV4Abrigo.tirar(a, c, j);
		});
	}

	/**
	 * A FOGUEIRA QUE NÃO FECHA NADA NÃO SEGURA O CAVAR (a 7ª onda, o item 3a): o buraco com o tampão GERADO (o do
	 * {@code oBuracoSemTampaoPostoElaCava}: sem brecha posta), N2, e uma fogueira acesa a exatamente o raio dela na horizontal de onde ele está
	 * (fora do raio dele, dentro do raio + 2): o plano não sai por falta de brecha, não pelo calor. Ela cava e sai ao lado dele, fora do raio.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_buraco_fogo", timeoutTicks = TEMPO)
	public void oBuracoComFogueiraForaDoPontoElaCava(GameTestHelper a) {
		GameTestsV4Abrigo.arena(a);
		a.setBlock(new BlockPos(4, -1, 4), Blocks.AIR);
		a.setBlock(new BlockPos(4, -2, 4), Blocks.AIR);
		GameTestsV4Abrigo.por(a, 4, 0, 4, TERRA, false);
		ServerPlayer j = GameTestsV4Abrigo.jogador(a, 4.5, -2, 4.5);
		long semente = 0x4A0EL;
		int raio = CustosDoCaminho.raioDaFogueira(semente);
		BlockPos f = fogueira(a, 4, 0, 4 - raio);
		CriaturaDoVirus c = GameTestsV4Abrigo.criatura(a, 4, 0, 8, semente, 2);
		GameTestsV4Abrigo.aoFim(a, TEMPO, c, j);
		GameTestsV4Abrigo.cacar(c, j);
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		Olhadas o = new Olhadas(a, c, e);
		a.onEachTick(o::ver);
		a.succeedWhen(() -> {
			a.assertTrue(e.cavadas >= 1, "a fogueira a " + raio + " blocos (fora do raio dele) segurou o cavar: o tampão gerado não tem brecha; " + o);
			a.assertFalse(PonteDaEntidade.enterrando(c), "ainda se enterrando");
			BlockPos p = c.blockPosition();
			a.assertFalse(CustosDoCaminho.dentroDoRaio(p.getX(), p.getY(), p.getZ(), f.getX(), f.getY(), f.getZ(), raio),
					"ela saiu da terra dentro do raio da fogueira acesa: em " + onde(a, c).toShortString());
			double d = Math.sqrt(c.distanceToSqr(j));
			a.assertTrue(d <= 2.6, "saiu longe do jogador: " + d);
			GameTestsV4Abrigo.medida(String.format(Locale.ROOT, "o buraco com a fogueira fora do ponto (o raio %d): ela cavou e saiu a %.1f blocos dele; %s",
					raio, d, o));
			GameTestsV4Abrigo.tirar(a, c, j);
		});
	}

	/**
	 * A PORTA GUARDADA PELO FOGO NÃO ARMA O CAVAR (a 7ª onda, o item 3b; a 8ª, o item 1): o prédio de pedra GERADA (o vão de 9 × 9) com a
	 * porta de madeira POSTA na parede sul, a única brecha ({@link #predioComAPortaPosta}); uma fogueira acesa 4 blocos fora da porta (o raio 4
	 * dela fecha a porta e o lugar de forçá-la), a mais do raio + 2 dele e dela (de lado, a ≤ 10 dele e no cubo de 12 dela). Ele no FUNDO do
	 * prédio, a 2 da parede de trás (o abrigo mais comum: ele longe da porta). O plano sai nulo PELO CALOR (com as fogueiras apagadas, o
	 * caminho entra pela porta e chega a ele): nenhuma cavada enquanto a fogueira queima (5 s). Até a 8ª onda, a porta posta era BECO na busca
	 * (o nó dela expandido com o tipo DOOR_WOOD_CLOSED do jogo, de colisão parcial: a varredura da caixa dela, do lugar dela, batia na folha),
	 * e com ele longe da porta o plano não saía nem sem a fogueira (a rodada do f16388b0, 04:44: "sem as fogueiras também", 712 nós).
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_porta_fogo", timeoutTicks = 200)
	public void aPortaGuardadaPeloFogoNaoArmaOCavar(GameTestHelper a) {
		predioComAPortaPosta(a);
		BlockPos f = fogueira(a, 4, 0, 15);
		ServerPlayer j = GameTestsV4Abrigo.jogador(a, 4.5, 0, 2.5);
		CriaturaDoVirus c = GameTestsV4Abrigo.criatura(a, 11, 0, 7, sementeDeRaio(0x4A05L, 4), 2);
		semCavarEnquantoQueima(a, c, j, f, "a porta guardada pelo fogo, ele no fundo");
	}

	/** O prédio de pedra GERADA do item 3b (o vão de 9 × 9, 2 de altura) com a porta de madeira POSTA na parede sul, a única brecha. */
	static void predioComAPortaPosta(GameTestHelper a) {
		GameTestsV4Abrigo.arena(a);
		GameTestsV4Abrigo.caixa(a, 4, 6, 5, PEDRA, false);
		BlockState baixo = Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.SOUTH).setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER);
		GameTestsV4Abrigo.por(a, 4, 0, 11, baixo, true);
		GameTestsV4Abrigo.por(a, 4, 1, 11, baixo.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), true);
	}

	/** A N2 com a fogueira {@code f} acesa: em 5 s, nenhuma cavada e ao menos uma olhada sem plano (o cenário), com a fogueira ainda acesa. */
	static void semCavarEnquantoQueima(GameTestHelper a, CriaturaDoVirus c, ServerPlayer j, BlockPos f, String nome) {
		GameTestsV4Abrigo.aoFim(a, 200, c, j);
		GameTestsV4Abrigo.cacar(c, j);
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		Olhadas o = new Olhadas(a, c, e);
		int[] semPlano = {0};
		boolean[] acabou = new boolean[1];
		a.onEachTick(() -> {
			if (acabou[0]) {
				return;
			}
			if (o.ver() && e.motivo().startsWith("o caminho da brecha")) {
				semPlano[0]++;
			}
			if (e.cavadas > 0) {
				acabou[0] = true;
				String m = String.format(Locale.ROOT, "%s: a porta posta, a única brecha, estava só fechada pelo calor, e ela CAVOU para dentro do "
						+ "prédio no tique %d (o sem plano pelo calor armou o cavar); %s", nome, a.getLevel().getGameTime() - o.t0, o);
				GameTestsV4Abrigo.tirar(a, c, j);
				a.fail(m);
			}
		});
		a.runAfterDelay(100, () -> {
			if (acabou[0]) {
				return;
			}
			acabou[0] = true;
			a.assertTrue(CampfireBlock.isLitCampfire(a.getLevel().getBlockState(f)), "a fogueira apagou");
			a.assertTrue(semPlano[0] >= 1, "o cenário não aconteceu: nenhuma olhada sem plano; " + o);
			GameTestsV4Abrigo.medida(String.format(Locale.ROOT, "%s: em 5 s, %d olhadas sem plano e nenhuma cavada; a busca da brecha: %s; %s", nome,
					semPlano[0], e.avaliadorDaBrecha().medida(), o));
			GameTestsV4Abrigo.tirar(a, c, j);
			a.succeed();
		});
	}

	/**
	 * A FOGUEIRA ALÉM DO JOGADOR FICA NA LISTA (a 7ª onda, o item 4): ela a 9 blocos dele (no cubo de 12 dela, e o dele não se varria), o
	 * jogador numa caixinha de pedra gerada (sem brecha), N2, e a fogueira acesa 4 blocos além dele, fora do cubo dela. A criatura de raio 6.
	 * A saída do cavar nunca cai no raio da fogueira acesa (com a lista sem a fogueira, ela saía da terra ao lado dele, dentro do raio). Ela
	 * fica presa numa gaiola de pedra gerada (o vão de 1 × 2 com o teto): solta, ela andava até ele antes de cavar, e a lista se refazia em
	 * volta de um lugar a menos de 12 da fogueira (a rodada do a12e09d5, 22/11/2026 03:47: verde sem o conserto, a saída em (7, 0, -1)).
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_lista_fogo", timeoutTicks = 260)
	public void aFogueiraAlemDoJogadorFicaNaLista(GameTestHelper a) {
		GameTestsV4Abrigo.arena(a);
		for (int x = 8; x <= 11; x++) {
			for (int z = -1; z <= 1; z++) {
				for (int y = 0; y <= 2; y++) {
					boolean vao = (x == 9 || x == 10) && z == 0 && y <= 1;
					GameTestsV4Abrigo.por(a, x, y, z, vao ? Blocks.AIR.defaultBlockState() : PEDRA, false);
				}
			}
		}
		// a gaiola dela, de pedra gerada: o vão de 1 × 2 em (0, 0, 0) com o teto (ela não anda até ele; a lista fica em volta daqui)
		for (int x = -1; x <= 1; x++) {
			for (int z = -1; z <= 1; z++) {
				for (int y = 0; y <= 2; y++) {
					boolean vao = x == 0 && z == 0 && y <= 1;
					GameTestsV4Abrigo.por(a, x, y, z, vao ? Blocks.AIR.defaultBlockState() : PEDRA, false);
				}
			}
		}
		BlockPos f = fogueira(a, 13, 0, 0);
		ServerPlayer j = GameTestsV4Abrigo.jogador(a, 9.5, 0, 0.5);
		long semente = sementeDeRaio(0x4A40L, 6);
		CriaturaDoVirus c = GameTestsV4Abrigo.criatura(a, 0, 0, 0, semente, 2);
		GameTestsV4Abrigo.aoFim(a, 260, c, j);
		GameTestsV4Abrigo.cacar(c, j);
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		Olhadas o = new Olhadas(a, c, e);
		boolean[] acabou = new boolean[1];
		boolean[] conferiu = new boolean[1];
		a.onEachTick(() -> {
			if (acabou[0]) {
				return;
			}
			o.ver();
			if (e.cavadas > 0 && !PonteDaEntidade.enterrando(c) && c.fase() != Fase.EMERGINDO) {
				conferiu[0] = true;
				BlockPos p = c.blockPosition();
				if (CustosDoCaminho.dentroDoRaio(p.getX(), p.getY(), p.getZ(), f.getX(), f.getY(), f.getZ(), 6)) {
					acabou[0] = true;
					String m = "ela saiu da terra DENTRO do raio da fogueira acesa, em " + onde(a, c).toShortString() + " (a fogueira fora da lista); " + o;
					GameTestsV4Abrigo.tirar(a, c, j);
					a.fail(m);
				}
			}
		});
		a.runAfterDelay(240, () -> {
			if (acabou[0]) {
				return;
			}
			acabou[0] = true;
			a.assertTrue(CampfireBlock.isLitCampfire(a.getLevel().getBlockState(f)), "a fogueira apagou");
			a.assertTrue(o.quantas >= 2, "o cenário não aconteceu: menos de 2 olhadas do roer; " + o);
			// a guarda do cenário (a 8ª onda, o item 9): sem a cavada, o teste não exercitava a regra (a saída nunca no raio)
			a.assertTrue(e.cavadas >= 1, "o cenário não aconteceu: ela não cavou (cavadas 0, saídas " + e.saidas + "); " + o);
			a.assertTrue(conferiu[0], "o cenário não aconteceu: ela cavou e não saiu da terra até o tique 240; " + o);
			GameTestsV4Abrigo.medida(String.format(Locale.ROOT, "a fogueira além do jogador (o raio 6): cavadas %d, ela em %s, nunca no raio; %s", e.cavadas,
					onde(a, c).toShortString(), o));
			GameTestsV4Abrigo.tirar(a, c, j);
			a.succeed();
		});
	}

	// ---------------------------------------------------------------- a porta aberta (a 7ª onda, o item 1)

	/**
	 * A PORTA ABERTA DEIXA ELA PASSAR (a 7ª onda da revisão, 22/11/2026, o item 1: a folha da porta aberta ocupa 3/16 do vão, e a navegação mira
	 * o meio do bloco): o cômodo de pedra gerada (o vão de 3 × 3) com a porta de madeira POSTA na parede sul (ou, com {@code alcapao}, dois
	 * alçapões abertos de pé no vão de 1 × 2), a noite 2, o jogador no MEIO do vão; ela, da largura dada e sem o gene de escalar, 4 blocos ao
	 * sul. A porta FORÇADA por ela (fechada: ela a abre de 6 a 10 s) ou DEIXADA aberta pelo jogador. Ela tem de estar DENTRO do cômodo (o meio
	 * dela no vão de 3 × 3, o {@link #dentroDoComodo}) ou tê-lo PEGADO do vão ({@link #alcancouDoVao}) em até {@link #DENTRO_EM} tiques
	 * depois de a porta abrir (a deixada: desde o começo). Com
	 * {@code vaoSemPorta}, o mesmo vão de 1 × 2 sem nada (a medida do vão sozinho). Ele no meio, a 3 do lado de fora de cada parede: com ele no
	 * fundo, a 2 do lado de fora da parede de trás, o caminho por fora também "chegava", e a 0,81 deu a volta pelo norte em duas rodadas (22/11/2026
	 * 04:32 e 05:35: "o caminho chega (14 nós)", ela em (8 ou 9, 0, 1)).
	 */
	static void aPortaAbertaDeixaPassar(GameTestHelper a, double largura, boolean forcada, boolean alcapao, int tempo) {
		aPortaAbertaDeixaPassar(a, largura, forcada, alcapao, false, tempo);
	}

	static void aPortaAbertaDeixaPassar(GameTestHelper a, double largura, boolean forcada, boolean alcapao, boolean vaoSemPorta, int tempo) {
		GameTestsV4Abrigo.arena(a);
		GameTestsV4Abrigo.comodo(a, 4, 4, PEDRA, false);
		if (vaoSemPorta) {
			GameTestsV4Abrigo.por(a, 4, 0, 6, Blocks.AIR.defaultBlockState(), false);
			GameTestsV4Abrigo.por(a, 4, 1, 6, Blocks.AIR.defaultBlockState(), false);
		} else if (alcapao) {
			BlockState al = Blocks.OAK_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.FACING, Direction.EAST).setValue(TrapDoorBlock.HALF, Half.BOTTOM)
					.setValue(TrapDoorBlock.OPEN, !forcada);
			GameTestsV4Abrigo.por(a, 4, 0, 6, al, true);
			GameTestsV4Abrigo.por(a, 4, 1, 6, al, true);
		} else {
			BlockState baixo = Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.SOUTH).setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER)
					.setValue(DoorBlock.OPEN, !forcada);
			GameTestsV4Abrigo.por(a, 4, 0, 6, baixo, true);
			GameTestsV4Abrigo.por(a, 4, 1, 6, baixo.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), true);
		}
		BlockPos porta = a.absolutePos(new BlockPos(4, 0, 6));
		ServerPlayer j = GameTestsV4Abrigo.jogador(a, 4.5, 0, 4.5);
		long semente = sementeDeLargura(0x4A30L, largura);
		CriaturaDoVirus c = GameTestsV4Abrigo.criatura(a, 4, 0, 10, semente, 2);
		GameTestsV4Abrigo.aoFim(a, tempo, c, j);
		GameTestsV4Abrigo.cacar(c, j);
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		String qual = vaoSemPorta ? "o vão sem porta" : (alcapao ? "o alçapão" : "a porta") + (forcada ? " forçado(a)" : " deixado(a) aberto(a)");
		long[] abriu = {forcada && !vaoSemPorta ? -1 : 0};
		long[] dentro = {-1};
		String[] como = {"dentro"};
		boolean[] acabou = new boolean[1];
		a.onEachTick(() -> {
			if (acabou[0]) {
				return;
			}
			long t = a.getTick();
			BlockState s = a.getLevel().getBlockState(porta);
			if (abriu[0] < 0 && s.hasProperty(DoorBlock.OPEN) && s.getValue(DoorBlock.OPEN)) {
				abriu[0] = t;
			}
			BlockPos r = onde(a, c);
			if (dentro[0] < 0 && (dentroDoComodo(a, c) || alcancouDoVao(a, c, j))) {
				dentro[0] = t;
				como[0] = dentroDoComodo(a, c) ? "dentro" : String.format(Locale.ROOT, "o alcançou do vão (z %.2f, ele com a vida %.1f%s)",
						c.getZ() - a.absolutePos(BlockPos.ZERO).getZ(), j.getHealth(), j.isDeadOrDying() ? ", pego" : "");
			}
			if (abriu[0] >= 0 && dentro[0] < 0 && t - abriu[0] > DENTRO_EM) {
				acabou[0] = true;
				String m = String.format(Locale.ROOT, "%s, a largura %.2f (a semente %x): aberta há %d tiques e ela NÃO entrou nem o alcançou; ela em %s (x %.3f, "
						+ "z %.2f, a face de dentro em 6), a fase %s, saídas %d; ele com a vida %.1f, o último golpe de %s; %s", qual, c.getBbWidth(), semente,
						t - abriu[0], r.toShortString(), c.getX() - a.absolutePos(BlockPos.ZERO).getX(), c.getZ() - a.absolutePos(BlockPos.ZERO).getZ(),
						c.fase(), e.saidas, j.getHealth(), j.getLastHurtByMob() == null ? "ninguém" : j.getLastHurtByMob() == c ? "ela" : "outro", e.motivo());
				GameTestsV4Abrigo.tirar(a, c, j);
				a.fail(m);
			}
		});
		a.succeedWhen(() -> {
			// a falha diz onde ela está e o que o roer viu (a 0,80 forçada caía no cliente sem abrir a porta: "aberta no tique -1", 22/11/2026)
			a.assertTrue(dentro[0] >= 0, String.format(Locale.ROOT, "%s ainda não deixou ela entrar nem alcançá-lo (aberta no tique %d): ela em %s "
					+ "(x %.2f, z %.2f), a fase %s, portas %d, batidas %d, saídas %d; %s", qual, abriu[0], onde(a, c).toShortString(),
					c.getX() - a.absolutePos(BlockPos.ZERO).getX(), c.getZ() - a.absolutePos(BlockPos.ZERO).getZ(), c.fase(), e.portas, e.batidas,
					e.saidas, e.motivo()));
			GameTestsV4Abrigo.medida(String.format(Locale.ROOT, "a porta aberta: %s, a largura %.2f: %s %d tiques depois de abrir", qual, c.getBbWidth(),
					como[0], dentro[0] - abriu[0]));
			GameTestsV4Abrigo.tirar(a, c, j);
		});
	}

	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_porta_forcada_063", timeoutTicks = 600)
	public void aPortaForcadaDeixaPassarALargura063(GameTestHelper a) {
		aPortaAbertaDeixaPassar(a, 0.63, true, false, 600);
	}

	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_porta_forcada_070", timeoutTicks = 600)
	public void aPortaForcadaDeixaPassarALargura070(GameTestHelper a) {
		aPortaAbertaDeixaPassar(a, 0.70, true, false, 600);
	}

	/**
	 * A porta forçada na largura 0,80: NÃO OBRIGATÓRIO (a 9ª onda, a decisão do integrador ~09:15 para o item 103: a causa não achada em
	 * ~20 min). Passa no trem sempre (o 24º e o 25º: 178 de 178) e caiu no cliente em 4 de 5 rodadas da 8ª onda (07:04, 07:19, 07:32 e
	 * 08:34), com a 4a5e e com a 4a9a, também no commit só com os testes; na 9ª passou no runall (outro lugar, 10:02) e sozinha em 3000
	 * (10:15). O que as quedas mostram: o plano sai ("ficar em (4, 0, 7), a 1ª PORTA") e a porta não abre, porque o lugar onde ela ACHA que
	 * ele está ({@code MetasDoAbrigo.ondeEle}) foi parar a sudeste do cômodo, a ~10 a 20 blocos (07:04: ela em (17, 2, 14) relativo, a 4,9
	 * dele; 07:32: em (15, 2, 19), a 3,9), e a caçada "alcança" esse ponto: ela vai para lá e não força nada. O mesmo aconteceu com o
	 * {@code GameTestsV4Abrigo.aPortaNaN2Abre} sozinho em 2600 (10:14: "batidas 1; a caçada alcança: o caminho de agora chega a ≤ 2,5 blocos
	 * (2611, 71, 21)", o alvo do caminho em (11, 0, 18) relativo). De onde vem esse ponto errado (a percepção, a memória ou a pista do
	 * ouvido, fora do abrigo) segue em aberto; a linha na lista do depois.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_porta_forcada_080", timeoutTicks = 600, required = false)
	public void aPortaForcadaDeixaPassarALargura080(GameTestHelper a) {
		aPortaAbertaDeixaPassar(a, 0.80, true, false, 600);
	}

	/** A largura máxima do genoma ({@code Genoma.LARGURA_MAXIMA}, 0,89 desde 22/11/2026; os testes de 0,90 e 0,99 de antes viraram este). */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_porta_forcada_max", timeoutTicks = 600)
	public void aPortaForcadaDeixaPassarALarguraMaxima(GameTestHelper a) {
		aPortaAbertaDeixaPassar(a, Genoma.LARGURA_MAXIMA, true, false, 600);
	}

	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_porta_aberta_063", timeoutTicks = 300)
	public void aPortaDeixadaAbertaDeixaPassarALargura063(GameTestHelper a) {
		aPortaAbertaDeixaPassar(a, 0.63, false, false, 300);
	}

	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_porta_aberta_070", timeoutTicks = 300)
	public void aPortaDeixadaAbertaDeixaPassarALargura070(GameTestHelper a) {
		aPortaAbertaDeixaPassar(a, 0.70, false, false, 300);
	}

	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_porta_aberta_080", timeoutTicks = 300)
	public void aPortaDeixadaAbertaDeixaPassarALargura080(GameTestHelper a) {
		aPortaAbertaDeixaPassar(a, 0.80, false, false, 300);
	}

	/** A porta deixada aberta na largura máxima ({@code Genoma.LARGURA_MAXIMA}; a 0,99 de antes ficava presa no vão). */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_porta_aberta_max", timeoutTicks = 300)
	public void aPortaDeixadaAbertaDeixaPassarALarguraMaxima(GameTestHelper a) {
		aPortaAbertaDeixaPassar(a, Genoma.LARGURA_MAXIMA, false, false, 300);
	}

	/** O alçapão aberto como porta na largura máxima. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_alcapao_aberto_max", timeoutTicks = 300)
	public void oAlcapaoDeixadoAbertoDeixaPassarALarguraMaxima(GameTestHelper a) {
		aPortaAbertaDeixaPassar(a, Genoma.LARGURA_MAXIMA, false, true, 300);
	}

	/**
	 * O vão de 1 × 2 sem porta na largura máxima (a regra escrita: "passa no vão de 1 bloco em qualquer escala"). A 0,99 de antes cabia com
	 * 0,005 de cada lado e ficava presa na boca do vão (as rodadas de 22/11/2026 04:30 e 04:43); a 0,89 passou em ~49 tiques.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_vao_max", timeoutTicks = 300)
	public void oVaoSemPortaDeixaPassarALarguraMaxima(GameTestHelper a) {
		aPortaAbertaDeixaPassar(a, Genoma.LARGURA_MAXIMA, false, false, true, 300);
	}

	// ---------------------------------------------------------------- o roer a cada estalo (a 7ª onda, o item 6)

	/**
	 * O ROER A CADA ESTALO NUM BLOCO MOLE (a 7ª onda, o item 6, a prova no lote da classe): o cômodo de terra POSTA, a N2, ela de fora e sem o
	 * gene de escalar; o 1º bloco sai em 4 a 8 s, com um ROER (106) a cada 20 tiques dele (os tiques contados pelo gancho, o
	 * {@code GameTestsV4Abrigo.estalosDoRoer}). A mesma conta do {@code aBrechaNoComodoDePedregulho} (o pedregulho, 15 a 30 s), num bloco que
	 * cabe nos 15 s do teste: o do pedregulho, sozinho no cliente, perdeu o ponto e foi embora antes E depois dos consertos (as rodadas de
	 * 22/11/2026 04:13 e 04:39), e o vermelho da mutação do ROER só no 1º estalo não saía lá. A conta de antes ("o último ≥ a 1ª rachadura +
	 * t - 20") passou com a mutação (a rodada do ANTES de 05:11: o 1º estalo da célula seguinte saiu no tique em que o bloco caiu).
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_roer_terra", timeoutTicks = TEMPO)
	public void oRoerMandaOROERACadaEstalo(GameTestHelper a) {
		GameTestsV4Abrigo.arena(a);
		GameTestsV4Abrigo.comodo(a, 4, 4, TERRA, true);
		ServerPlayer j = GameTestsV4Abrigo.jogador(a, 4.5, 0, 4.5);
		CriaturaDoVirus c = GameTestsV4Abrigo.criatura(a, 4, 0, 9, sementeDeLargura(0x4A60L, 0.80), 2);
		GameTestsV4Abrigo.aoFim(a, TEMPO, c, j);
		GameTestsV4Abrigo.cacar(c, j);
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		int[] estalos = GameTestsV4Abrigo.estalosDoRoer(a, c, e);
		a.succeedWhen(() -> {
			a.assertTrue(e.roidos >= 1, "nenhum bloco roído ainda (rachaduras: " + e.rachadasOnde.size() + "; " + e.motivo() + ")");
			int t = e.temposDeRoer.get(0);
			a.assertTrue(estalos[0] >= GameTestsV4Abrigo.estalosMinimos(t), "o roer não mandou o ROER (106) a cada estalo: " + estalos[0]
					+ " no 1º bloco, em " + t + " tiques (no mínimo " + GameTestsV4Abrigo.estalosMinimos(t) + ": 1 a cada 20)");
			GameTestsV4Abrigo.medida(String.format(Locale.ROOT, "o roer na terra: o 1º bloco em %d tiques, %d ROER nele (a 1ª rachadura no %d)", t,
					estalos[0], e.primeiraRachadura));
			GameTestsV4Abrigo.tirar(a, c, j);
		});
	}

	// ---------------------------------------------------------------- a 8ª onda da revisão (22/11/2026)

	/**
	 * A PORTA POSTA LONGE DELE DÁ O PLANO (a 8ª onda, o item 1, a alta): o prédio do item 3b sem fogueira, ele no fundo (a 2 da parede de
	 * trás, a 8,5 da porta), N2. O caminho da brecha entra pela porta (o nó dela não é beco: os vizinhos de dentro contam) e chega a ele: ela
	 * força a porta (6 a 10 s), e nenhuma cavada. Antes, a porta era beco (o tipo DOOR_WOOD_CLOSED do nó, de colisão parcial: a varredura da
	 * caixa dela, do lugar dela, batia na folha), o plano saía nulo, e ela cavava para dentro do prédio, ao lado dele.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_porta_longe", timeoutTicks = 500)
	public void aPortaPostaLongeDeleDaOPlano(GameTestHelper a) {
		predioComAPortaPosta(a);
		ServerPlayer j = GameTestsV4Abrigo.jogador(a, 4.5, 0, 2.5);
		CriaturaDoVirus c = GameTestsV4Abrigo.criatura(a, 11, 0, 7, sementeDeRaio(0x4A05L, 4), 2);
		GameTestsV4Abrigo.aoFim(a, 500, c, j);
		GameTestsV4Abrigo.cacar(c, j);
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		Olhadas o = new Olhadas(a, c, e);
		boolean[] acabou = new boolean[1];
		a.onEachTick(() -> {
			if (acabou[0]) {
				return;
			}
			o.ver();
			if (e.cavadas > 0) {
				acabou[0] = true;
				String m = String.format(Locale.ROOT, "a porta posta, longe dele, era a brecha, e ela CAVOU para dentro do prédio no tique %d; %s",
						a.getLevel().getGameTime() - o.t0, o);
				GameTestsV4Abrigo.tirar(a, c, j);
				a.fail(m);
			}
		});
		a.succeedWhen(() -> {
			a.assertTrue(e.portas >= 1, "a porta ainda não abriu (portas " + e.portas + ", batidas " + e.batidas + ", cavadas " + e.cavadas + "); " + o);
			GameTestsV4Abrigo.medida(String.format(Locale.ROOT, "a porta posta longe dele: aberta no tique %d, nenhuma cavada; a busca da brecha: %s; %s",
					a.getLevel().getGameTime() - o.t0, e.avaliadorDaBrecha().medida(), o));
			GameTestsV4Abrigo.tirar(a, c, j);
		});
	}

	/**
	 * A PORTA POSTA É ACHADA DE CADA LADO DO PRÉDIO (a 8ª onda, o item 1): o prédio do item 3b sem fogueira, ele no fundo, N2; ela parada (sem
	 * a IA) em cada lado de fora: diante da porta, no meio de cada lado, atrás dele e no canto de trás. De cada lugar, o plano da brecha
	 * ({@code PlanoDaBrecha.planejar}, a busca de verdade) sai pela porta. A rodada de 22/11/2026 07:51: com ela atrás da parede do fundo, as
	 * buscas acabavam sem passar pela porta (740 a 768 visitados, abaixo do teto), e ela cavava.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_porta_de_cada_lado", timeoutTicks = 60)
	public void aPortaPostaEAchadaDeCadaLado(GameTestHelper a) {
		predioComAPortaPosta(a);
		ServerPlayer j = GameTestsV4Abrigo.jogador(a, 4.5, 0, 2.5);
		CriaturaDoVirus c = GameTestsV4Abrigo.criatura(a, 11, 0, 7, sementeDeRaio(0x4A05L, 4), 2);
		c.setNoAi(true);
		GameTestsV4Abrigo.aoFim(a, 60, c, j);
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		int[][] lugares = {{4, 14}, {11, 7}, {-3, 7}, {4, -1}, {11, -1}, {-3, -1}};
		a.runAfterDelay(2, () -> {
			BlockPos o = a.absolutePos(BlockPos.ZERO);
			List<String> falhas = new ArrayList<>();
			List<String> todos = new ArrayList<>();
			for (int[] l : lugares) {
				c.moveTo(o.getX() + l[0] + 0.5, o.getY(), o.getZ() + l[1] + 0.5, 0.0F, 0.0F);
				PlanoDaBrecha.Plano plano = PlanoDaBrecha.planejar(c, j.position(), e);
				String linha = String.format(Locale.ROOT, "(%d, %d): %s", l[0], l[1], plano == null ? "SEM PLANO, " + e.motivo()
						: "o plano em " + plano.celulas().get(0).subtract(o).toShortString() + " (chega " + plano.chega() + ")");
				if (plano == null) {
					// a sonda: os nós da porta e de perto dela na busca que não saiu
					int[][] nos = {{4, 0, 12}, {4, 0, 11}, {4, 1, 11}, {4, 0, 10}, {3, 0, 12}, {5, 0, 12}};
					StringBuilder sb = new StringBuilder(" [os nós:");
					for (int[] n : nos) {
						sb.append(String.format(Locale.ROOT, " (%d, %d, %d) %s;", n[0], n[1], n[2],
								e.avaliadorDaBrecha().noNoTeste(o.getX() + n[0], o.getY() + n[1], o.getZ() + n[2])));
					}
					linha += sb.append("]");
					falhas.add(linha);
				}
				todos.add(linha);
			}
			String busca = e.avaliadorDaBrecha().medida().toString();
			GameTestsV4Abrigo.tirar(a, c, j);
			a.assertTrue(falhas.isEmpty(), "a porta posta não saiu no plano de " + falhas.size() + " lugares: " + String.join("; ", falhas) + "; a busca: " + busca);
			GameTestsV4Abrigo.medida("a porta posta de cada lado: " + String.join("; ", todos) + "; a busca da brecha: " + busca);
			a.succeed();
		});
	}

	/**
	 * A FOGUEIRA DENTRO, PERTO DELE, NÃO ARMA O CAVAR (a 8ª onda, o item 1): o prédio do item 3b, ele no fundo, a fogueira acesa dentro a
	 * 3,5 dele (o raio 4 dela corta o vão de lado a lado), N2, ela de fora a mais do raio + 2. Com o calor, o caminho não chega a ele; com as
	 * fogueiras apagadas, entra pela porta e chega: o sem plano é passageiro, e nenhuma cavada enquanto a fogueira queima (5 s). Antes, a
	 * porta era beco também sem o calor, o cavar armava, e ela saía dentro do prédio, ao lado dele (a regra da distância, de antes da 7ª
	 * onda, segurava esse cavar: a fogueira a até o raio + 2 dele).
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_fogo_dentro", timeoutTicks = 200)
	public void aFogueiraDentroPertoDeleNaoArmaOCavar(GameTestHelper a) {
		predioComAPortaPosta(a);
		BlockPos f = fogueira(a, 4, 0, 6);
		ServerPlayer j = GameTestsV4Abrigo.jogador(a, 4.5, 0, 2.5);
		CriaturaDoVirus c = GameTestsV4Abrigo.criatura(a, 11, 0, 7, sementeDeRaio(0x4A05L, 4), 2);
		semCavarEnquantoQueima(a, c, j, f, "a fogueira dentro, a 3,5 dele");
	}

	/**
	 * O PASSAGEIRO DESARMA O CAVAR ARMADO ANTES (a 8ª onda, o item 7): o prédio da porta guardada pelo fogo com ele perto da porta (o desenho da
	 * 7ª onda, em que a busca sem o calor já saía pela porta). Um "sem brecha" de outra causa posto 1 tique antes de uma olhada pelo calor (o
	 * gancho {@code armarCavarNoTeste}, no tique entre duas olhadas das metas) não pode cavar: a olhada pelo calor achou a brecha posta e o
	 * desfaz, como o plano achado. Antes, o "pelo calor" só mudava o motivo, e o cavar armado antes cavava para dentro do prédio.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_pelo_calor_desarma", timeoutTicks = 280)
	public void oPassageiroDesarmaOCavarArmadoAntes(GameTestHelper a) {
		predioComAPortaPosta(a);
		fogueira(a, 4, 0, 15);
		ServerPlayer j = GameTestsV4Abrigo.jogador(a, 4.5, 0, 8.5);
		CriaturaDoVirus c = GameTestsV4Abrigo.criatura(a, 11, 0, 7, sementeDeRaio(0x4A05L, 4), 2);
		GameTestsV4Abrigo.aoFim(a, 280, c, j);
		GameTestsV4Abrigo.cacar(c, j);
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		Olhadas o = new Olhadas(a, c, e);
		long[] pelaCalor = {-1};
		long[] armado = {-1};
		boolean[] acabou = new boolean[1];
		a.onEachTick(() -> {
			if (acabou[0]) {
				return;
			}
			long agora = a.getLevel().getGameTime();
			if (o.ver() && armado[0] < 0 && e.motivo().contains("pelo calor") && c.distanceTo(j) <= 9.0) {
				pelaCalor[0] = agora;
			}
			if (armado[0] < 0 && pelaCalor[0] >= 0 && agora == pelaCalor[0] + 19) {
				e.armarCavarNoTeste(agora);
				armado[0] = agora;
			}
			if (e.cavadas > 0) {
				acabou[0] = true;
				String m = (armado[0] < 0 ? "ela cavou antes de o teste armar o cavar (o cenário errado)"
						: "o cavar armado no tique " + (armado[0] - o.t0) + " sobreviveu à olhada pelo calor seguinte e cavou no tique " + (agora - o.t0))
						+ "; " + o;
				GameTestsV4Abrigo.tirar(a, c, j);
				a.fail(m);
			}
		});
		a.runAfterDelay(260, () -> {
			if (acabou[0]) {
				return;
			}
			acabou[0] = true;
			a.assertTrue(armado[0] >= 0 && a.getLevel().getGameTime() - armado[0] >= 45, "o cenário não aconteceu: nenhuma olhada pelo calor "
					+ "com ela a ≤ 9 dele a tempo (armado no tique " + (armado[0] < 0 ? -1 : armado[0] - o.t0) + "); " + o);
			GameTestsV4Abrigo.medida(String.format(Locale.ROOT, "o passageiro desarma: armado no tique %d, nenhuma cavada; %s", armado[0] - o.t0, o));
			GameTestsV4Abrigo.tirar(a, c, j);
			a.succeed();
		});
	}

	/**
	 * Os dois alçapões de madeira POSTOS de través no vão de 1 × 2 do cômodo de 3 × 3, abertos (postos no chão do vão olhando através dele: o
	 * FACING ao longo da passagem, a folha de pé no meio do vão, sem nada atrás dela).
	 */
	static void alcapoesAtravessados(GameTestHelper a) {
		GameTestsV4Abrigo.arena(a);
		GameTestsV4Abrigo.comodo(a, 4, 4, PEDRA, false);
		BlockState al = Blocks.OAK_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.FACING, Direction.SOUTH).setValue(TrapDoorBlock.OPEN, true);
		GameTestsV4Abrigo.por(a, 4, 0, 6, al.setValue(TrapDoorBlock.HALF, Half.BOTTOM), true);
		GameTestsV4Abrigo.por(a, 4, 1, 6, al.setValue(TrapDoorBlock.HALF, Half.TOP), true);
	}

	/**
	 * O ALÇAPÃO DE TRAVÉS SEGURA ELA NA N1 (a 8ª onda, o item 2): os alçapões abertos de pé no meio do vão ({@link #alcapoesAtravessados})
	 * são parede para o jogador e para todo bicho, e para ela também: só a folha ENCOSTADA num vizinho de face cheia deixa de segurá-la. Na
	 * N1 ela só bate (as batidas) e fica de fora. Antes, o mixin da porta aberta apagava toda folha aberta, e ela atravessava sem bater.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_alcapao_travessa_n1", timeoutTicks = 280)
	public void oAlcapaoAtravessadoSeguraElaNaN1(GameTestHelper a) {
		alcapoesAtravessados(a);
		ServerPlayer j = GameTestsV4Abrigo.jogador(a, 4.5, 0, 4.5);
		CriaturaDoVirus c = GameTestsV4Abrigo.criatura(a, 4, 0, 10, sementeDeLargura(0x4A30L, 0.80), 1);
		GameTestsV4Abrigo.aoFim(a, 280, c, j);
		GameTestsV4Abrigo.cacar(c, j);
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		boolean[] acabou = new boolean[1];
		a.onEachTick(() -> {
			if (acabou[0]) {
				return;
			}
			if (dentroDoComodo(a, c) || j.isDeadOrDying() || j.getLastHurtByMob() == c) {
				acabou[0] = true;
				String m = "na N1, ela ATRAVESSOU o alçapão de través aberto (a folha de pé no meio do vão) ou o alcançou por ele (golpeado "
						+ (j.getLastHurtByMob() == c) + ", pego " + j.isDeadOrDying() + "): ela em " + onde(a, c).toShortString()
						+ ", batidas " + e.batidas + "; " + e.motivo();
				GameTestsV4Abrigo.tirar(a, c, j);
				a.fail(m);
			}
		});
		a.runAfterDelay(260, () -> {
			if (acabou[0]) {
				return;
			}
			acabou[0] = true;
			a.assertTrue(e.batidas >= 1, "o cenário não aconteceu: ela não bateu no alçapão de través (batidas 0); " + e.motivo());
			GameTestsV4Abrigo.medida("o alçapão de través na N1: " + e.batidas + " batidas, ela de fora");
			GameTestsV4Abrigo.tirar(a, c, j);
			a.succeed();
		});
	}

	/**
	 * O ALÇAPÃO DE TRAVÉS ELA FORÇA NA N2 (a 8ª onda, o item 2; a 9ª, o laço): o mesmo vão; da N2, o TempoDeRoer dá PORTA à folha de través
	 * posta, ela a força (6 a 10 s cada, com as batidas): forçar a folha que JÁ ESTÁ ABERTA de través é ROMPÊ-LA (o bloco sai, com o som de
	 * romper, e o vão fica livre; a decisão do integrador, 22/11/2026 ~09:15). Ela entra depois de forçar, com no máximo uma forçada por
	 * folha. Antes da 8ª onda, ela entrava sem forçar nada; na 8ª, forçar a fechava, e o alçapão fechado no vão voltava a ser porta (o laço).
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_alcapao_travessa_n2", timeoutTicks = 700)
	public void oAlcapaoAtravessadoElaForcaNaN2(GameTestHelper a) {
		alcapoesAtravessados(a);
		ServerPlayer j = GameTestsV4Abrigo.jogador(a, 4.5, 0, 4.5);
		CriaturaDoVirus c = GameTestsV4Abrigo.criatura(a, 4, 0, 10, sementeDeLargura(0x4A30L, 0.80), 2);
		GameTestsV4Abrigo.aoFim(a, 700, c, j);
		GameTestsV4Abrigo.cacar(c, j);
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		BlockPos baixo = a.absolutePos(new BlockPos(4, 0, 6));
		long[] dentro = {-1};
		boolean[] acabou = new boolean[1];
		a.onEachTick(() -> {
			if (acabou[0] || dentro[0] >= 0 || !dentroDoComodo(a, c) && !alcancouDoVao(a, c, j)) {
				return;
			}
			if (e.portas == 0) {
				acabou[0] = true;
				String m = "na N2, ela entrou (ou o alcançou do vão) SEM forçar o alçapão de través: ela em " + onde(a, c).toShortString() + ", batidas "
						+ e.batidas + "; "
						+ e.motivo();
				GameTestsV4Abrigo.tirar(a, c, j);
				a.fail(m);
				return;
			}
			dentro[0] = a.getTick();
		});
		a.succeedWhen(() -> {
			a.assertTrue(dentro[0] >= 0, "ela ainda não entrou nem o alcançou do vão (portas " + e.portas + ", batidas " + e.batidas + "); " + e.motivo());
			BlockState s = a.getLevel().getBlockState(baixo);
			a.assertFalse(s.is(Blocks.OAK_TRAPDOOR), "o alçapão de baixo, aberto de través, não foi rompido: " + s);
			a.assertTrue(e.portas <= 2, "o laço: " + e.portas + " forçadas nos dois alçapões (no máximo uma por folha)");
			GameTestsV4Abrigo.medida(String.format(Locale.ROOT, "o alçapão de través na N2: %d forçados, %d batidas, dentro no tique %d", e.portas,
					e.batidas, dentro[0]));
			GameTestsV4Abrigo.tirar(a, c, j);
		});
	}

	/**
	 * A PORTA ENTRE BATENTES SEM FACE FIRME NÃO É ZONA SEGURA (a 9ª onda, o laço; a decisão do integrador, 22/11/2026 ~09:15): o cômodo de
	 * pedra gerada com a porta de carvalho POSTA no vão de 1 × 2 da parede sul e o {@code batente} POSTO dos dois lados dela, nas duas alturas
	 * (a cerca de carvalho ou a grade de ferro: sem face cheia, e mais caros de roer que a porta), a dobradiça do lado de um deles. A folha
	 * aberta fica contra o batente, sem face firme: de través aberta e fechada. N2, ele no meio do cômodo, ela 4 blocos ao sul. Ela força a
	 * porta fechada (abre) e ROMPE a aberta de través (o bloco sai, e o vão fica livre), com no máximo 2 forçadas, e entra (ou o alcança do
	 * vão). Antes, ela abria pela metade de baixo, fechava pela de cima (o forçar alternava o OPEN) e replanejava sem fim: zona segura a noite
	 * toda (a conferência da 8ª onda, o wf_08fd097a-f34: o caso da cela arrombada do presídio, a porta posta entre as grades geradas).
	 */
	static void aPortaEntreBatentes(GameTestHelper a, BlockState batente, String qual) {
		GameTestsV4Abrigo.arena(a);
		GameTestsV4Abrigo.comodo(a, 4, 4, PEDRA, false);
		for (int y = 0; y <= 1; y++) {
			GameTestsV4Abrigo.por(a, 3, y, 6, batente, true);
			GameTestsV4Abrigo.por(a, 5, y, 6, batente, true);
		}
		BlockState baixo = Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.SOUTH).setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER)
				.setValue(DoorBlock.HINGE, DoorHingeSide.LEFT).setValue(DoorBlock.OPEN, false);
		GameTestsV4Abrigo.por(a, 4, 0, 6, baixo, true);
		GameTestsV4Abrigo.por(a, 4, 1, 6, baixo.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), true);
		BlockPos porta = a.absolutePos(new BlockPos(4, 0, 6));
		ServerPlayer j = GameTestsV4Abrigo.jogador(a, 4.5, 0, 4.5);
		CriaturaDoVirus c = GameTestsV4Abrigo.criatura(a, 4, 0, 10, sementeDeLargura(0x4A30L, 0.70), 2);
		GameTestsV4Abrigo.aoFim(a, 800, c, j);
		GameTestsV4Abrigo.cacar(c, j);
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		long[] dentro = {-1};
		boolean[] acabou = new boolean[1];
		a.onEachTick(() -> {
			if (acabou[0]) {
				return;
			}
			if (e.portas > 2) {
				acabou[0] = true;
				String m = String.format(Locale.ROOT, "%s: o LAÇO: %d forçadas na mesma porta (no máximo 2: abrir a fechada, romper a aberta de través); a "
						+ "porta agora %s; ela em %s; %s", qual, e.portas, a.getLevel().getBlockState(porta), onde(a, c).toShortString(), e.motivo());
				GameTestsV4Abrigo.tirar(a, c, j);
				a.fail(m);
				return;
			}
			if (dentro[0] < 0 && (dentroDoComodo(a, c) || alcancouDoVao(a, c, j))) {
				dentro[0] = a.getTick();
			}
		});
		a.succeedWhen(() -> {
			a.assertTrue(dentro[0] >= 0, String.format(Locale.ROOT, "%s: ela ainda não entrou nem o alcançou do vão (portas %d, batidas %d); a porta %s; ela "
					+ "em %s; %s", qual, e.portas, e.batidas, a.getLevel().getBlockState(porta), onde(a, c).toShortString(), e.motivo()));
			GameTestsV4Abrigo.medida(String.format(Locale.ROOT, "%s: %d forçadas, %d batidas, dentro (ou o alcançou) no tique %d; a porta %s", qual,
					e.portas, e.batidas, dentro[0], a.getLevel().getBlockState(porta).getBlock().getName().getString()));
			GameTestsV4Abrigo.tirar(a, c, j);
		});
	}

	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_porta_entre_cercas", timeoutTicks = 800)
	public void aPortaEntreCercasNaoPrendeEla(GameTestHelper a) {
		aPortaEntreBatentes(a, Blocks.OAK_FENCE.defaultBlockState(), "a porta posta entre cercas");
	}

	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_porta_entre_grades", timeoutTicks = 800)
	public void aPortaEntreGradesNaoPrendeEla(GameTestHelper a) {
		aPortaEntreBatentes(a, Blocks.IRON_BARS.defaultBlockState(), "a porta posta entre grades de ferro");
	}

	/**
	 * O ALÇAPÃO DE TRAVÉS COM UMA BARREIRA DE DENTRO, SEM LAÇO (a 9ª onda, o laço do alçapão): os alçapões de través ({@link
	 * #alcapoesAtravessados}) e, por dentro, a fileira de vidro POSTO em z = 4 (x de 3 a 5, as três alturas), ele atrás dela em (4.5, 0, 3.5),
	 * N2. Ela força cada alçapão uma vez (rompe a folha aberta de través: no máximo 2 forçadas) e quebra o vidro. Antes (a 8ª onda), forçar
	 * fechava o alçapão, o fechado no vão voltava ao caminho como nó TRAPDOOR, ela o reabria de través, e assim sem fim, sem chegar ao vidro
	 * (a conferência da 8ª onda, o verificador, com o pedregulho no lugar do vidro).
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_alcapao_barreira", timeoutTicks = 900)
	public void oAlcapaoAtravessadoComBarreiraSemLaco(GameTestHelper a) {
		alcapoesAtravessados(a);
		for (int x = 3; x <= 5; x++) {
			for (int y = 0; y <= 2; y++) {
				GameTestsV4Abrigo.por(a, x, y, 4, Blocks.GLASS.defaultBlockState(), true);
			}
		}
		ServerPlayer j = GameTestsV4Abrigo.jogador(a, 4.5, 0, 3.5);
		CriaturaDoVirus c = GameTestsV4Abrigo.criatura(a, 4, 0, 10, sementeDeLargura(0x4A30L, 0.70), 2);
		GameTestsV4Abrigo.aoFim(a, 900, c, j);
		GameTestsV4Abrigo.cacar(c, j);
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		boolean[] acabou = new boolean[1];
		a.onEachTick(() -> {
			if (acabou[0] || e.portas <= 2) {
				return;
			}
			acabou[0] = true;
			String m = String.format(Locale.ROOT, "o LAÇO do alçapão: %d forçadas nos dois alçapões (no máximo uma por folha), vidros %d; o de baixo agora %s; "
					+ "ela em %s; %s", e.portas, e.vidros, a.getLevel().getBlockState(a.absolutePos(new BlockPos(4, 0, 6))), onde(a, c).toShortString(),
					e.motivo());
			GameTestsV4Abrigo.tirar(a, c, j);
			a.fail(m);
		});
		a.succeedWhen(() -> {
			a.assertTrue(e.vidros >= 1, String.format(Locale.ROOT, "ela não chegou à barreira de dentro (vidros 0, portas %d, batidas %d); ela em %s; %s",
					e.portas, e.batidas, onde(a, c).toShortString(), e.motivo()));
			GameTestsV4Abrigo.medida(String.format(Locale.ROOT, "o alçapão de través com a barreira de dentro: %d forçadas, %d vidros", e.portas, e.vidros));
			GameTestsV4Abrigo.tirar(a, c, j);
		});
	}

	/**
	 * A VENEZIANA ESCONDE O JOGADOR (a 8ª onda, o item 3): a janela de vidro (1 × 2) na parede sul do cômodo de pedra gerada, com os alçapões
	 * de madeira abertos na face de dentro, rentes ao vidro (postos clicando o vidro por dentro: a folha de pé contra ele). A linha do olhar
	 * dela (a forma VISUAL, com ela no contexto), de fora até ele, para na folha, como a de todo mundo; sem os alçapões, passa pelo vidro.
	 * Antes, o mixin da porta aberta apagava a folha também para o olhar dela (o getVisualShape do jogo chama o getCollisionShape).
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_veneziana", timeoutTicks = 60)
	public void aVenezianaEscondeOJogador(GameTestHelper a) {
		GameTestsV4Abrigo.arena(a);
		GameTestsV4Abrigo.comodo(a, 4, 4, PEDRA, false);
		GameTestsV4Abrigo.por(a, 4, 0, 6, Blocks.GLASS.defaultBlockState(), false);
		GameTestsV4Abrigo.por(a, 4, 1, 6, Blocks.GLASS.defaultBlockState(), false);
		BlockState folha = Blocks.OAK_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.FACING, Direction.NORTH).setValue(TrapDoorBlock.OPEN, true);
		GameTestsV4Abrigo.por(a, 4, 0, 5, folha.setValue(TrapDoorBlock.HALF, Half.BOTTOM), true);
		GameTestsV4Abrigo.por(a, 4, 1, 5, folha.setValue(TrapDoorBlock.HALF, Half.TOP), true);
		CriaturaDoVirus c = GameTestsV4Abrigo.criatura(a, 4, 0, 12, sementeDeLargura(0x4A30L, 0.80), 2);
		c.setNoAi(true);
		GameTestsV4Abrigo.aoFim(a, 60, c);
		Vec3 de = Vec3.atLowerCornerOf(a.absolutePos(new BlockPos(4, 0, 12))).add(0.5, 1.2, 0.5);
		Vec3 ate = Vec3.atLowerCornerOf(a.absolutePos(new BlockPos(4, 0, 4))).add(0.5, 1.5, 0.5);
		a.runAfterDelay(2, () -> {
			boolean comVeneziana = Percepcao.linhaLivre(c, de, ate);
			a.setBlock(new BlockPos(4, 0, 5), Blocks.AIR);
			a.setBlock(new BlockPos(4, 1, 5), Blocks.AIR);
			boolean semVeneziana = Percepcao.linhaLivre(c, de, ate);
			GameTestsV4Abrigo.tirar(a, c);
			a.assertFalse(comVeneziana, "o olhar dela atravessou a veneziana de alçapão aberto, rente ao vidro");
			a.assertTrue(semVeneziana, "a montagem: sem a veneziana, o vidro não deixou o olhar passar");
			GameTestsV4Abrigo.medida("a veneziana esconde: com ela, o olhar para na folha; sem ela, passa pelo vidro");
			a.succeed();
		});
	}

	/**
	 * A CABINE DA POLÍCIA DEIXA ELA PASSAR (a 8ª onda, o item 4): a parede da cabine das Ruínas (GERADA, a {@code PAREDE_DA_CABINE}) no vão de
	 * 1 × 2, na forma da porta aberta ou na do vão: os dois batentes de 3/16 deixam 10/16 = 0,625, menos que a menor largura do genoma (0,63).
	 * A passagem aberta gerada deixa passar a criatura como a porta aberta (a regra do integrador, 22/11/2026 ~06:22). Na largura máxima,
	 * ela entra no cômodo em até 15 s. Antes, ficava presa na boca, e a saída de emergência a levava.
	 */
	static void aPassagemGeradaDeixaPassar(GameTestHelper a, int forma, String qual) {
		GameTestsV4Abrigo.arena(a);
		GameTestsV4Abrigo.comodo(a, 4, 4, PEDRA, false);
		BlockState cabine = BlocosDa4R.PAREDE_DA_CABINE.defaultBlockState().setValue(BlocosDa4R.FORMA_10, forma);
		GameTestsV4Abrigo.por(a, 4, 0, 6, cabine, false);
		GameTestsV4Abrigo.por(a, 4, 1, 6, cabine, false);
		ServerPlayer j = GameTestsV4Abrigo.jogador(a, 4.5, 0, 4.5);
		long semente = sementeDeLargura(0x4A30L, Genoma.LARGURA_MAXIMA);
		CriaturaDoVirus c = GameTestsV4Abrigo.criatura(a, 4, 0, 10, semente, 2);
		GameTestsV4Abrigo.aoFim(a, 300, c, j);
		GameTestsV4Abrigo.cacar(c, j);
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		long[] dentro = {-1};
		a.onEachTick(() -> {
			if (dentro[0] < 0 && (dentroDoComodo(a, c) || alcancouDoVao(a, c, j))) {
				dentro[0] = a.getTick();
			}
		});
		a.succeedWhen(() -> {
			a.assertTrue(dentro[0] >= 0, String.format(Locale.ROOT, "%s (gerada, o vão de 0,625) não deixou ela entrar nem alcançá-lo: a largura %.2f, ela em %s, a fase "
					+ "%s, saídas %d; %s", qual, c.getBbWidth(), onde(a, c).toShortString(), c.fase(), e.saidas, e.motivo()));
			GameTestsV4Abrigo.medida(String.format(Locale.ROOT, "%s: a largura %.2f, %s no tique %d", qual, c.getBbWidth(),
					dentroDoComodo(a, c) ? "dentro" : "o alcançou do vão", dentro[0]));
			GameTestsV4Abrigo.tirar(a, c, j);
		});
	}

	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_cabine_porta", timeoutTicks = 300)
	public void aCabineDaPoliciaDeixaPassarPelaPortaAberta(GameTestHelper a) {
		aPassagemGeradaDeixaPassar(a, BlocosDa4R.CABINE_PORTA_ABERTA, "a porta aberta da cabine da polícia");
	}

	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_cabine_vao", timeoutTicks = 300)
	public void aCabineDaPoliciaDeixaPassarPeloVao(GameTestHelper a) {
		aPassagemGeradaDeixaPassar(a, BlocosDa4R.CABINE_VAO, "o vão da cabine da polícia");
	}

	/**
	 * O ALÇAPÃO ABERTO NO PISO NÃO É CHÃO PARA A SAÍDA (a 8ª onda, o item 5): ele num bolso de pedra gerada (fechado a leste, a oeste e ao
	 * sul), e a célula ao norte dele em cima de um alçapão de madeira aberto no piso, sobre o vão. O lugar de sair do cavar (o
	 * {@code LugaresDeSair.pertoDoAlvo}) nunca é a célula em cima do alçapão aberto: ela sairia ali e cairia pelo vão. Antes, o chão se
	 * conferia pela colisão sem o contexto dela, e a folha de pé do alçapão aberto contava como chão.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_alcapao_no_piso", timeoutTicks = 40)
	public void oAlcapaoAbertoNoPisoNaoEhChao(GameTestHelper a) {
		GameTestsV4Abrigo.arena(a);
		for (int y = 0; y <= 1; y++) {
			GameTestsV4Abrigo.por(a, 3, y, 4, PEDRA, false);
			GameTestsV4Abrigo.por(a, 5, y, 4, PEDRA, false);
			GameTestsV4Abrigo.por(a, 4, y, 5, PEDRA, false);
		}
		a.setBlock(new BlockPos(4, -2, 3), Blocks.AIR);
		GameTestsV4Abrigo.por(a, 4, -1, 3, Blocks.OAK_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.FACING, Direction.NORTH)
				.setValue(TrapDoorBlock.OPEN, true), true);
		ServerPlayer j = GameTestsV4Abrigo.jogador(a, 4.5, 0, 4.5);
		CriaturaDoVirus c = GameTestsV4Abrigo.criatura(a, -6, 0, -6, sementeDeLargura(0x4A30L, 0.80), 2);
		c.setNoAi(true);
		GameTestsV4Abrigo.aoFim(a, 40, c, j);
		a.runAfterDelay(2, () -> {
			BlockPos lugar = LugaresDeSair.pertoDoAlvo(a.getLevel(), c, j.position(), j, true);
			BlockPos rel = lugar == null ? null : lugar.subtract(a.absolutePos(BlockPos.ZERO));
			GameTestsV4Abrigo.tirar(a, c, j);
			a.assertFalse(new BlockPos(4, 0, 3).equals(rel), "o lugar de sair do cavar é a célula em cima do alçapão aberto no piso (4, 0, 3): ela "
					+ "cairia pelo vão");
			GameTestsV4Abrigo.medida("o alçapão aberto no piso não é chão: o lugar de sair " + (rel == null ? "nenhum" : rel.toShortString()));
			a.succeed();
		});
	}

	/**
	 * A LUZ DA TOCHA PERTO DA FOGUEIRA CUSTA NA BUSCA SEM O CALOR (a 8ª onda, o item 6): a busca "de quando as fogueiras apagarem" só não paga
	 * a luz que a própria fogueira explica (a emissão dela menos a distância). Uma tocha de parede ilumina o lugar (13) a 5 da fogueira acesa
	 * (que daria só 10 ali): ele paga a luz da tocha. O controle: o lugar a 2 da fogueira, que só ela ilumina (13), sai de graça. Antes, todo
	 * lugar a até 7 de uma fogueira da lista saía de graça, a luz de qualquer fonte.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_luz_da_tocha", timeoutTicks = 60)
	public void aLuzDaTochaPertoDaFogueiraCustaSemOCalor(GameTestHelper a) {
		GameTestsV4Abrigo.arena(a);
		GameTestsV4Abrigo.por(a, 2, 0, 2, PEDRA, false);
		a.setBlock(new BlockPos(3, 0, 2), Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.EAST));
		fogueira(a, 4, 0, 7);
		AvaliadorDaCriatura av = new AvaliadorDaCriatura(true);
		a.runAfterDelay(10, () -> {
			ServerLevel level = a.getLevel();
			av.fontes().refazer(level, a.absolutePos(new BlockPos(4, 0, 4)), null);
			BlockPos daTocha = a.absolutePos(new BlockPos(4, 0, 2));
			BlockPos daFogueira = a.absolutePos(new BlockPos(4, 0, 9));
			int luzT = level.getBrightness(LightLayer.BLOCK, daTocha);
			int luzF = level.getBrightness(LightLayer.BLOCK, daFogueira);
			a.assertTrue(luzT >= 12 && luzF >= 12 && av.fontes().fogueiras().size() == 1, "a montagem: a luz " + luzT + " e " + luzF + ", "
					+ av.fontes().fogueiras().size() + " fogueiras na lista");
			float cT = av.custoDaLuzNoTeste(level, daTocha, true);
			float cF = av.custoDaLuzNoTeste(level, daFogueira, true);
			a.assertTrue(cT > 0.0F, "sem o calor, a luz da TOCHA (" + luzT + ", a 5 da fogueira) saiu de graça");
			a.assertTrue(cF == 0.0F, "sem o calor, a luz da própria fogueira (" + luzF + ", a 2 dela) custou " + cF);
			GameTestsV4Abrigo.medida(String.format(Locale.ROOT, "a luz sem o calor: a da tocha (%d) custa %.1f, a da fogueira (%d) %.1f", luzT, cT, luzF,
					cF));
			a.succeed();
		});
	}

	/**
	 * A LISTA VÊ A FOGUEIRA ALÉM DO DESTINO A 6 DELA (a 8ª onda, o item 8): ela em (0, 0, 0), o destino (o ponto, a pista) em (6, 0, 0), o
	 * jogador longe (a 40), a fogueira acesa em (13, 0, 0), fora do cubo dela e do dele. O incluirDestino varre o cubo do destino (a folga do
	 * cobre é a do refazer, o maior raio + 2), e a fogueira, a 7 do destino, entra na lista. Antes, o cobre (a folga do maior raio só) dava o
	 * destino a 6 dela por coberto, e a saída do cavar perto do ponto podia cair no raio dela.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_lista_destino", timeoutTicks = 40)
	public void aListaVeAFogueiraAlemDoDestino(GameTestHelper a) {
		GameTestsV4Abrigo.arena(a);
		BlockPos f = fogueira(a, 13, 0, 0);
		a.runAfterDelay(2, () -> {
			FontesDeCalor fontes = new FontesDeCalor();
			fontes.refazer(a.getLevel(), a.absolutePos(BlockPos.ZERO), a.absolutePos(new BlockPos(40, 0, 0)));
			a.assertFalse(fontes.fogueiras().contains(f), "a montagem: a fogueira já no cubo dela ou dele");
			fontes.incluirDestino(a.getLevel(), a.absolutePos(new BlockPos(6, 0, 0)));
			a.assertTrue(fontes.fogueiras().contains(f), "a fogueira a 7 além do destino (a 6 dela, Chebyshev) ficou fora da lista");
			GameTestsV4Abrigo.medida("a lista vê a fogueira além do destino a 6 dela: " + fontes.fogueiras().size() + " na lista");
			a.succeed();
		});
	}

	// ---------------------------------------------------------------- o gancho do levantar (a 7ª onda, o item 8)

	/**
	 * O LEVANTAR SAI PELO GANCHO (a 7ª onda, o item 8): o fim do atordoado manda o evento 103 pelo {@code emitir}, que guarda o tique no
	 * servidor, como os outros 7 eventos nossos (antes saía pelo {@code broadcastEntityEvent} direto, e o {@code emitidoEm(LEVANTAR)} ficava em
	 * -1 com o evento saindo). O atordoado do dano acumulado (o {@code pedirAtordoado} sem dano antes: 4 a 8 s caída e o levantar; o grande se
	 * enterra e não levanta); no 1º tique de volta à caça, o 103 tem tique. A conferência é nesse tique (a rodada do a12e09d5, 22/11/2026
	 * 03:47: de pé, ela pegou o jogador perto, a graça a enterrou, e a falha saiu como "ainda ENTERRANDO", sem dizer do gancho).
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_levantar", timeoutTicks = 400)
	public void oLevantarSaiPeloGancho(GameTestHelper a) {
		GameTestsV4Abrigo.arena(a);
		ServerPlayer j = GameTestsV4Abrigo.jogador(a, 1.5, 0, 1.5);
		CriaturaDoVirus c = GameTestsV4Abrigo.criatura(a, 1, 0, 4, 7L, 3);
		GameTestsV4Abrigo.aoFim(a, 400, c, j);
		GameTestsV4Abrigo.cacar(c, j);
		boolean foi = c.pedirAtordoado(a.getLevel().damageSources().generic());
		a.assertTrue(foi && c.fase() == Fase.ATORDOADA, "o pedido do atordoado não a atordoou: " + c.fase());
		long[] voltou = {-1};
		a.onEachTick(() -> {
			if (voltou[0] >= 0 || c.fase() != Fase.CACA) {
				return;
			}
			voltou[0] = a.getLevel().getGameTime();
			if (c.emitidoEm(EventosDaCriatura.LEVANTAR) < 0) {
				GameTestsV4Abrigo.tirar(a, c, j);
				a.fail("ela levantou (de volta à caça no tique " + voltou[0] + ") e o evento LEVANTAR (103) não tem tique no gancho: o emitidoEm "
						+ c.emitidoEm(EventosDaCriatura.LEVANTAR));
			}
		});
		a.succeedWhen(() -> {
			a.assertTrue(voltou[0] >= 0, "ainda " + c.fase() + " (não voltou à caça)");
			GameTestsV4Abrigo.medida("o levantar pelo gancho: o 103 no tique " + c.emitidoEm(EventosDaCriatura.LEVANTAR) + ", de volta à caça no "
					+ voltou[0]);
			GameTestsV4Abrigo.tirar(a, c, j);
		});
	}
}
