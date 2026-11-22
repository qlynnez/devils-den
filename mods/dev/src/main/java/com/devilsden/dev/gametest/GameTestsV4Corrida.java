package com.devilsden.dev.gametest;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.jetbrains.annotations.Nullable;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.goals.abrigo.EstadoDoAbrigo;
import com.devilsden.criaturas.goals.abrigo.Fogueiras;
import com.devilsden.criaturas.goals.abrigo.MetasDoAbrigo;
import com.devilsden.criaturas.goals.abrigo.PonteDaEntidade;
import com.devilsden.criaturas.navegacao.AvaliadorDaCriatura;
import com.devilsden.criaturas.navegacao.NavegacaoDaCriatura;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A CORRIDA DA ESCALADORA NA PAREDE (o pedido do integrador, 21/11/2026 ~19:2x; a V4, pacote 2, o abrigo). As quedas só no cliente (o
 * {@code aBrechaNoComodoDePedregulho} e o {@code oBlocoQueASilenciosaRoiSoSeOuveDePerto}): a criatura nunca chegou a planejar a brecha. A
 * suspeita, reproduzida aqui DE PROPÓSITO no mundo plano do trem, antes de qualquer conserto:
 * <ul>
 * <li>o {@code RoerOAbrigo.canUse} olha pela 1ª vez no 1º tique dela, DENTRO do {@code super.tick()} da entidade, antes do
 * {@code caca().tique()} que percebe: o ponto (o último conhecido) ainda não existe, e a olhada gasta a vaga de 20 tiques (o
 * {@code proximoPlano}) sem planejar;</li>
 * <li>nas olhadas seguintes, a escaladora está na parede (fora do chão), e o {@code MetasDoAbrigo.alcanca} diz "no ar: na dúvida, alcança":
 * nenhum plano enquanto ela estiver lá.</li>
 * </ul>
 * Os dois testes põem a escaladora da queda do cliente (a semente {@code 4a02}: a largura 0,99, a altura 1,43, escala) encostada na parede
 * de fora, no ar, a 1 bloco do chão, quando a caçada começa: a 1ª olhada é sem o ponto e com ela na parede. O {@link #aEscaladoraNaParedeSemOPontoRoi}
 * é o cômodo do teste da brecha (a parede de 4 de altura, sem beiral: ela pode passar por cima e planejar no telhado). O
 * {@link #aEscaladoraPresaSobOBeiralRoi} é o abrigo fechado com BEIRAL (o telhado 1 bloco além das paredes, como em muita casa de jogador): ela
 * sobe e fica presa debaixo dele, fora do chão em toda olhada. Os dois exigem que ela comece a roer (a 1ª rachadura); o do beiral, também
 * sem a saída de emergência antes (presa na parede de um abrigo fechado, ela tem de roer a parede, não sumir e voltar); o da parede sem
 * beiral, desde 21/11/2026 22:2x, também o PLANO em até 3 s ({@link #PLANO_ATE}: ela planeja no 1º momento em que pisa). A falha mostra cada
 * olhada do {@code canUse} (o {@code estado.motivo} do diagnóstico, com onde ela estava).
 * <p>
 * O CONSERTO (aprovado pelo integrador, 21/11/2026 ~19:4x; o mesmo ramo, depois do {@code 05196a90}, com estes testes sem mudança): a
 * escaladora presa na parede (batendo em cima: o {@code MetasDoAbrigo.presaNaParede}) não conta como no ar, e o alcançar se julga pelo chão
 * debaixo dela; a olhada sem alvo ou sem ponto não gasta a vaga dos 20 tiques; o pulo, a queda e a subida livre seguem como antes. A prova nas
 * duas pontas: a rodada no cliente no {@code 05196a90} (o do beiral vermelho, as olhadas "no ar, escalando") e a do conserto (os dois verdes).
 * <p>
 * A classe nova (e não a {@code GameTestsV4Abrigo}) porque a família dev-gt-v4-abrigo está com a AA-V6; os ajudantes são os de lá (o mesmo
 * pacote). Cada teste no seu lote (a regra do integrador: a criatura caça qualquer jogador perto dela). Roda no trem, depois do build, com a
 * linha {@code --gametest GameTestsV4Corrida:GameTestsV4Abrigo} do expresso; no cliente de teste, pelo {@code /test runall gametestsv4corrida}.
 */
public class GameTestsV4Corrida implements FabricGameTest {
	private static final BlockState PEDREGULHO = Blocks.COBBLESTONE.defaultBlockState();
	private static final BlockState TERRA = Blocks.DIRT.defaultBlockState();
	/** A escaladora da queda do cliente (o {@code aBrechaNoComodoDePedregulho}, 21/11/2026 17:23): a largura 0,99, a altura 1,43. */
	static final long ESCALADORA = 0x4A02L;
	/** O tempo de cada teste (15 s): no trem, a escaladora do teste da brecha planeja em ~1 s. */
	static final int TEMPO = 300;
	/**
	 * O plano da escaladora na parede SEM beiral em até 3 s (o pedido do integrador, 21/11/2026 22:2x): ela sobe livre ("no ar") e planeja no
	 * 1º momento em que pisa, no telhado ou na base. Com a olhada "no ar" gastando a vaga de 20 tiques, as olhadas a pegavam fora do chão a cada
	 * volta (sobe, chega ao alto, cai, sobe de novo), e o plano vinha por volta do tique 120 (as duas rodadas no cliente de 21/11/2026 22:08 e
	 * 22:13).
	 */
	static final int PLANO_ATE = 60;

	/**
	 * As OLHADAS do {@code RoerOAbrigo.canUse}: cada {@code estado.motivo} novo (o objeto, não o texto: cada saída escreve um) é uma olhada;
	 * o motivo vazio é o plano. Guarda a 1ª, as 12 primeiras e o 1º plano, com o tique e onde ela estava (no chão, na parede, no ar).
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
		/** As olhadas na parede que saíram pelo "no ar" (a caçada alcança, na dúvida). */
		int noArNaParede;
		@Nullable
		String primeira;
		boolean planejou;
		/** O tique do 1º plano (-1: nenhum ainda). */
		long tPlano = -1;

		Olhadas(GameTestHelper a, CriaturaDoVirus c, EstadoDoAbrigo e) {
			this.a = a;
			this.c = c;
			this.e = e;
			this.t0 = a.getLevel().getGameTime();
			this.ultimo = e.motivo();
		}

		/** Um tique do teste: a olhada nova, se houve (true: houve). */
		boolean ver() {
			String m = this.e.motivo();
			if (m == this.ultimo) {
				return false;
			}
			this.ultimo = m;
			this.quantas++;
			long t = this.a.getLevel().getGameTime() - this.t0;
			boolean parede = !this.c.onGround() && this.c.onClimbable();
			if (parede) {
				this.naParede++;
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
						this.c.onGround() ? "no chão" : parede ? "na parede" : "no ar", this.c.getY() - this.a.absolutePos(BlockPos.ZERO).getY()));
			}
			return true;
		}

		@Override
		public String toString() {
			return String.format(Locale.ROOT, "%d olhadas (%d na parede, %d delas pelo \"no ar\"; o 1º plano no tique %d): %s%s", this.quantas,
					this.naParede, this.noArNaParede, this.tPlano, String.join("; ", this.linhas),
					this.quantas > this.linhas.size() ? String.format(Locale.ROOT, " (+%d fora da lista)", this.quantas - this.linhas.size()) : "");
		}
	}

	/**
	 * A escaladora encostada na face de fora da parede (a face em {@code zFace}, ela ao sul dela, olhando para o norte), no ar a {@code y}
	 * do chão, na noite N. O corpo fica a 0,02 bloco da face: no 1º passo da caçada ela bate na parede e sobe.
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
	 * O abrigo fechado com BEIRAL em volta de (cx, 0, cz): o vão de (2 × meio - 1)² e 3 de altura, as paredes a {@code meio} do meio, e o
	 * telhado (o y 3) 1 bloco além delas em volta toda.
	 */
	static void abrigoComBeiral(GameTestHelper a, int cx, int cz, int meio, BlockState parede, boolean posto) {
		for (int dx = -meio - 1; dx <= meio + 1; dx++) {
			for (int dz = -meio - 1; dz <= meio + 1; dz++) {
				GameTestsV4Abrigo.por(a, cx + dx, 3, cz + dz, parede, posto);
				boolean dentro = Math.abs(dx) <= meio && Math.abs(dz) <= meio;
				boolean borda = Math.abs(dx) == meio || Math.abs(dz) == meio;
				for (int dy = 0; dy <= 2; dy++) {
					if (dentro && borda) {
						GameTestsV4Abrigo.por(a, cx + dx, dy, cz + dz, parede, posto);
					} else {
						a.setBlock(new BlockPos(cx + dx, dy, cz + dz), Blocks.AIR);
					}
				}
			}
		}
	}

	/**
	 * A ESCALADORA NA PAREDE, SEM O PONTO, NO CÔMODO DO TESTE DA BRECHA: o cômodo de pedregulho posto (o mesmo do
	 * {@code aBrechaNoComodoDePedregulho}, a parede SEM beiral), na N2, o jogador no meio; ela encostada na parede sul, no ar. A 1ª olhada do
	 * {@code canUse} é sem o ponto e com ela na parede. Ela sobe livre e tem de PLANEJAR em até 3 s ({@link #PLANO_ATE}: no 1º momento em que
	 * pisa, no telhado ou na base; o pedido do integrador, 21/11/2026 22:2x) e começar a roer (a 1ª rachadura, onde for: a parede ou o telhado)
	 * nos 15 s.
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
			if (!o.planejou && a.getLevel().getGameTime() - o.t0 > PLANO_ATE) {
				// sem plano em 3 s: falha já, com as olhadas (e tira o que o teste pôs)
				acabou[0] = true;
				String m = "a escaladora na parede sem beiral não planejou em 3 s (ela tem de planejar no 1º momento em que pisa, no telhado ou na base); " + o;
				GameTestsV4Abrigo.tirar(a, c, j);
				a.fail(m);
			}
		});
		a.succeedWhen(() -> {
			a.assertTrue(!e.rachadasOnde.isEmpty(), "a escaladora na parede não começou a roer (nenhuma rachadura); " + o);
			a.assertTrue(o.primeira != null && o.primeira.startsWith("sem ponto"),
					"o cenário não aconteceu: a 1ª olhada não foi sem o ponto (" + o.primeira + "); " + o);
			a.assertTrue(o.tPlano >= 0 && o.tPlano <= PLANO_ATE, "o 1º plano depois de 3 s: no tique " + o.tPlano + "; " + o);
			BlockPos onde = e.rachadasOnde.get(0);
			GameTestsV4Abrigo.medida(String.format(Locale.ROOT, "a escaladora na parede, sem o ponto, no cômodo: o plano no tique %d, a 1ª rachadura no tique %d, em %s; %s",
					o.tPlano, e.primeiraRachadura - o.t0, onde.toShortString(), o));
			GameTestsV4Abrigo.tirar(a, c, j);
		});
	}

	/**
	 * A ESCALADORA PRESA SOB O BEIRAL: o abrigo fechado de pedregulho posto com beiral (o vão de 5 × 5 e 3 de altura), na N2, o jogador no
	 * meio; ela posta JÁ presa, encostada na parede sul com a cabeça a 0,01 bloco do beiral (o beiral a segura fora do chão; ela nunca pisa).
	 * Ela tem de começar a roer (a 1ª rachadura) nos 15 s, SEM a saída de emergência antes: presa na parede de um abrigo fechado, ela rói a
	 * parede. (Até 22/11/2026 ela era posta a 1 bloco do chão: com a olhada no ar sem gastar a vaga, o {@code 66c0b43f}, ela caía, pousava no
	 * tique 7 e planejava do chão antes de subir, a rodada no cliente de 22/11/2026 00:55, e o teste não passava mais pela regra da presa.)
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_beiral", timeoutTicks = TEMPO)
	public void aEscaladoraPresaSobOBeiralRoi(GameTestHelper a) {
		GameTestsV4Abrigo.arena(a);
		abrigoComBeiral(a, 5, 5, 3, PEDREGULHO, true);
		ServerPlayer j = GameTestsV4Abrigo.jogador(a, 5.5, 0, 5.5);
		CriaturaDoVirus c = naParede(a, 5.5, 1.0, 9.0, ESCALADORA, 2);
		// já presa: a cabeça a 0,01 bloco debaixo do beiral (o y 3), encostada na parede; e a navegação com a velocidade de quem já andou (a
		// rodada no cliente de 22/11/2026 01:04: posta no ar, ela CAÍA, porque o speedModifier de uma navegação que nunca achou caminho é 0, e
		// o empurrão da aranha, sem caminho no ar, não a movia até a parede)
		c.moveTo(c.getX(), a.absolutePos(BlockPos.ZERO).getY() + 3.0 - c.getBbHeight() - 0.01, c.getZ(), 180.0F, 0.0F);
		c.getNavigation().setSpeedModifier(1.0);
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
				// presa na parede, ela sumiu pela saída de emergência sem roer: falha já, com o que ela viu (e tira o que o teste pôs)
				acabou[0] = true;
				String m = String.format(Locale.ROOT, "presa na parede debaixo do beiral, ela não roeu: a saída de emergência a tirou de lá no tique %d; %s",
						a.getLevel().getGameTime() - o.t0, o);
				GameTestsV4Abrigo.tirar(a, c, j);
				a.fail(m);
			}
		});
		a.succeedWhen(() -> {
			a.assertTrue(!e.rachadasOnde.isEmpty(), "presa na parede debaixo do beiral, ela não começou a roer (nenhuma rachadura); " + o);
			a.assertTrue(o.naParede >= 1, "o cenário não aconteceu: nenhuma olhada com ela presa na parede; " + o);
			BlockPos onde = e.rachadasOnde.get(0);
			GameTestsV4Abrigo.medida(String.format(Locale.ROOT, "a escaladora presa sob o beiral: a 1ª rachadura no tique %d, em %s, saídas %d; %s",
					e.primeiraRachadura - o.t0, onde.toShortString(), e.saidas, o));
			GameTestsV4Abrigo.tirar(a, c, j);
		});
	}

	/**
	 * A FOGUEIRA QUE APAGA NÃO ARMA O CAVAR (o 22º expresso, 22/11/2026: o {@code aFogueiraApagaEElaChega} caiu; o pedido do integrador): o
	 * cômodo de terra posta com a fogueira acesa no meio e o jogador ao lado dela, na N2, a criatura do teste que caiu ({@code 4a05}, não
	 * escala). O plano da brecha não sai enquanto a fogueira queima (o calor fecha o caminho), e o {@code RoerOAbrigo} olha a cada 20 tiques.
	 * NA HORA PIOR, logo depois da 2ª olhada sem plano com a fogueira acesa (ela já espera fora do raio), a fogueira apaga (o {@code LIT} falso
	 * e a lenha a 0, como a pá do jogo) e a lista das fontes de calor da navegação dela se refaz na hora (a lista se refaz a cada 10 tiques: o
	 * teste tira essa fase do acaso). A próxima olhada do roer vem 20 tiques depois, e a do {@code TrapacasDoAbrigo} em até 10, já sem o
	 * calor. Com o "sem plano" pelo calor armando o cavar, ela cava SEMPRE para dentro do cômodo; com a regra escrita (o cavar só sem brecha
	 * posta), nenhuma cavada, e ela rói a parede.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4c_fogueira", timeoutTicks = TEMPO)
	public void aFogueiraQueApagaNaoArmaOCavar(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		GameTestsV4Abrigo.arena(a);
		GameTestsV4Abrigo.comodo(a, 4, 4, TERRA, true);
		a.setBlock(new BlockPos(4, 0, 4), Blocks.CAMPFIRE.defaultBlockState());
		BlockPos f = a.absolutePos(new BlockPos(4, 0, 4));
		Fogueiras.definirLenha(level, f, 5000);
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
				// (o cavar olha antes do próximo plano, já sem o calor)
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
}
