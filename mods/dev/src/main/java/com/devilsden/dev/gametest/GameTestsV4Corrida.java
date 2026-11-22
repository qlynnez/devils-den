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
import com.devilsden.criaturas.goals.abrigo.MetasDoAbrigo;
import com.devilsden.criaturas.goals.abrigo.PonteDaEntidade;
import com.devilsden.criaturas.navegacao.AvaliadorDaCriatura;
import com.devilsden.criaturas.navegacao.CustosDoCaminho;
import com.devilsden.criaturas.navegacao.NavegacaoDaCriatura;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;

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

		/** Um tique do teste: o 1º chão, e a olhada nova, se houve (true: houve). */
		boolean ver() {
			long t = this.a.getLevel().getGameTime() - this.t0;
			if (this.tChao < 0 && this.c.onGround()) {
				this.tChao = t;
			}
			String m = this.e.motivo();
			if (m == this.ultimo) {
				return false;
			}
			this.ultimo = m;
			this.quantas++;
			boolean parede = !this.c.onGround() && this.c.onClimbable();
			boolean presa = this.presa();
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
						this.c.onGround() ? "no chão" : presa ? "presa" : parede ? "na parede" : "no ar",
						this.c.getY() - this.a.absolutePos(BlockPos.ZERO).getY()));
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

	/** A 1ª semente de {@code base} em diante com a largura a ±0,012 da pedida, sem o gene de escalar (a porta, não a parede). */
	static long sementeDeLargura(long base, double largura) {
		for (long s = base; ; s++) {
			Genoma g = Genomas.sortear(s);
			if (Math.abs(g.largura() - largura) <= 0.012 && !g.escalador()) {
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
	 * A PORTA GUARDADA PELO FOGO NÃO ARMA O CAVAR (a 7ª onda, o item 3b): o prédio de pedra GERADA (o vão de 9 × 9) com a porta de madeira
	 * POSTA na parede sul, a única brecha; uma fogueira acesa 4 blocos fora da porta (o raio 4 dela fecha a porta e o lugar de forçá-la), a
	 * mais do raio + 2 dele (3 blocos para dentro da porta) e dela (de lado, a ≤ 10 dele e no cubo de 12 dela). O plano sai nulo PELO CALOR
	 * (com as fogueiras apagadas, a porta é a brecha): nenhuma cavada enquanto a fogueira queima (5 s). Ele perto da porta: o caminho da
	 * brecha que não chega serve pelo nó mais perto dele, e a porta posta não leva para dentro na busca (o jogo só aceita o vizinho da porta
	 * que ela alcança em linha reta do lugar dela); com ele no fundo do prédio, a 2 da parede de trás, o nó mais perto era o de fora, atrás
	 * da parede, e o plano não saía nem sem a fogueira (a rodada do f16388b0, 04:44: "sem as fogueiras também", 712 nós, o fim no norte).
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_porta_fogo", timeoutTicks = 200)
	public void aPortaGuardadaPeloFogoNaoArmaOCavar(GameTestHelper a) {
		GameTestsV4Abrigo.arena(a);
		GameTestsV4Abrigo.caixa(a, 4, 6, 5, PEDRA, false);
		BlockState baixo = Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.SOUTH).setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER);
		GameTestsV4Abrigo.por(a, 4, 0, 11, baixo, true);
		GameTestsV4Abrigo.por(a, 4, 1, 11, baixo.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), true);
		BlockPos f = fogueira(a, 4, 0, 15);
		ServerPlayer j = GameTestsV4Abrigo.jogador(a, 4.5, 0, 8.5);
		CriaturaDoVirus c = GameTestsV4Abrigo.criatura(a, 11, 0, 7, sementeDeRaio(0x4A05L, 4), 2);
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
				String m = String.format(Locale.ROOT, "a porta posta, a única brecha, estava só fechada pelo calor, e ela CAVOU para dentro do prédio no "
						+ "tique %d (o sem plano pelo calor armou o cavar); %s", a.getLevel().getGameTime() - o.t0, o);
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
			GameTestsV4Abrigo.medida(String.format(Locale.ROOT, "a porta guardada pelo fogo: em 5 s, %d olhadas sem plano e nenhuma cavada; %s", semPlano[0], o));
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
		a.onEachTick(() -> {
			if (acabou[0]) {
				return;
			}
			o.ver();
			if (e.cavadas > 0 && !PonteDaEntidade.enterrando(c) && c.fase() != Fase.EMERGINDO) {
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
	 * dela além da face de dentro da parede) em até {@link #DENTRO_EM} tiques depois de a porta abrir (a deixada: desde o começo). Com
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
		double faceDeDentro = a.absolutePos(BlockPos.ZERO).getZ() + 6.0;
		String qual = vaoSemPorta ? "o vão sem porta" : (alcapao ? "o alçapão" : "a porta") + (forcada ? " forçado(a)" : " deixado(a) aberto(a)");
		long[] abriu = {forcada && !vaoSemPorta ? -1 : 0};
		long[] dentro = {-1};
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
			if (dentro[0] < 0 && c.getZ() < faceDeDentro && r.getX() >= 3 && r.getX() <= 5) {
				dentro[0] = t;
			}
			if (abriu[0] >= 0 && dentro[0] < 0 && t - abriu[0] > DENTRO_EM) {
				acabou[0] = true;
				String m = String.format(Locale.ROOT, "%s, a largura %.2f (a semente %x): aberta há %d tiques e ela NÃO entrou; ela em %s (z %.2f, a face "
						+ "de dentro em 6), a fase %s, saídas %d; %s", qual, c.getBbWidth(), semente, t - abriu[0], r.toShortString(),
						c.getZ() - a.absolutePos(BlockPos.ZERO).getZ(), c.fase(), e.saidas, e.motivo());
				GameTestsV4Abrigo.tirar(a, c, j);
				a.fail(m);
			}
		});
		a.succeedWhen(() -> {
			a.assertTrue(dentro[0] >= 0, qual + " ainda não deixou ela entrar (aberta no tique " + abriu[0] + ")");
			GameTestsV4Abrigo.medida(String.format(Locale.ROOT, "a porta aberta: %s, a largura %.2f: dentro %d tiques depois de abrir", qual, c.getBbWidth(),
					dentro[0] - abriu[0]));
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

	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_porta_forcada_080", timeoutTicks = 600)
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
