package com.devilsden.dev.gametest;

import java.util.List;

import com.devilsden.criaturas.DevilsDenCriaturas;
import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.noite.EstadoDaNoite;
import com.devilsden.criaturas.noite.KitDaPrimeiraNoite;
import com.devilsden.criaturas.noite.MorteNaNoite;
import com.devilsden.criaturas.noite.TesteDoDiretor;
import com.mojang.brigadier.tree.CommandNode;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.advancements.Advancement;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;

/**
 * Os GameTests da V5, pacote 1 (o diretor e a noite como jogo, 20/11/2026; a família dev-gt-v5: SÓ a V5 escreve aqui). O mundo plano do
 * GameTest não é o do Devils Den: o diretor do mundo não roda nele sozinho, e cada teste o move tique a tique pelo {@code TesteDoDiretor}.
 * Cada teste que junta criatura e jogador vai num LOTE PRÓPRIO (o integrador, 20/11/2026 ~02:35: com as metas da V4, a criatura de um teste
 * caçaria o jogador de outro), e o relógio e a dificuldade do mundo também pedem o lote próprio. E todo teste com a criatura viva por mais
 * de alguns tiques começa DE NOITE (o integrador, ~03:35: o sol da V4 a enterra de dia em qualquer mundo, com o céu à vista) e devolve o
 * relógio do começo ao terminar (os lotes das outras frentes contam com o dia do mundo de teste).
 * <p>
 * Os do pedido (4.14): o Pacífico enterra e a sequência não avança; o título nas bordas; a conquista "Ela voltou". E mais: a graça (o pego
 * enterra as dele e a noite seguinte vem um degrau abaixo), o kit uma vez só, o que cai de noite dura até o dia, os comandos e as conquistas
 * carregadas. Rodam no trem, depois do build: {@code gradlew.bat :dev:runGametest}.
 */
public class GameTestsV5 implements FabricGameTest {
	static final List<String> CONQUISTAS = List.of("raiz", "primeira_noite", "noite_7", "noite_30", "no_escuro", "ela_voltou", "o_fogo", "a_luz");

	/** Um dia inteiro à frente do relógio de agora (a noite do teste é nova). */
	static long diaNovo(ServerLevel level) {
		return (Math.floorDiv(level.getDayTime(), 24_000L) + 2L) * 24_000L;
	}

	static void relogio(ServerLevel level, long dayTime) {
		level.setDayTime(dayTime);
		TesteDoDiretor.esquecerRelogio(level);
	}

	static ServerPlayer jogador(GameTestHelper ajudante, BlockPos relativo) {
		ServerPlayer j = GameTestsV0.jogadorEmSobrevivencia(ajudante);
		BlockPos p = ajudante.absolutePos(relativo);
		j.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0.0F, 0.0F);
		return j;
	}

	static void sair(GameTestHelper ajudante, ServerPlayer j) {
		TesteDoDiretor.esquecer(ajudante.getLevel(), j.getUUID());
		if (!j.isRemoved()) {
			GameTestsV0.remover(ajudante, j);
		}
	}

	// ---------------------------------------------------------------- os 3 do pedido

	/** O Pacífico: a criatura do diretor se enterra e sai do mundo; a noite que passou pelo Pacífico não conta (a sequência fica). */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v5_pacifico", timeoutTicks = 300)
	public void oPacificoEnterraEASequenciaNaoAvanca(GameTestHelper ajudante) {
		ServerLevel level = ajudante.getLevel();
		MinecraftServer servidor = level.getServer();
		Difficulty antes = level.getDifficulty();
		long relogioAntes = level.getDayTime();
		long dia = diaNovo(level);
		relogio(level, dia + 18_000L);
		ServerPlayer j = jogador(ajudante, new BlockPos(1, 1, 1));
		TesteDoDiretor.abrirNoite(level, j);
		EstadoDaNoite.Jogador ej = TesteDoDiretor.jogador(level, j.getUUID());
		ej.sequencia = 3;
		ej.recorde = 3;
		CriaturaDoVirus c = TesteDoDiretor.porCacadora(level, j, ajudante.absolutePos(new BlockPos(1, 1, 9)));
		ajudante.assertTrue(c != null, "o diretor não pôs a criatura");
		servidor.setDifficulty(Difficulty.PEACEFUL, true);
		ajudante.onEachTick(() -> TesteDoDiretor.tique(level));
		ajudante.runAfterDelay(90, () -> {
			ajudante.assertTrue(c.isRemoved(), "no Pacífico ela não saiu do mundo: " + c.fase());
			ajudante.assertTrue(ej.pacifico, "a noite não marcou o Pacífico");
			servidor.setDifficulty(antes, true);
			relogio(level, dia + 23_440L);
			TesteDoDiretor.presencaCheia(level, j.getUUID());
		});
		ajudante.runAfterDelay(140, () -> {
			ajudante.assertTrue(ej.fechada, "a noite não fechou nas 23.459");
			ajudante.assertTrue(ej.sequencia == 3, "a sequência andou com o Pacífico: " + ej.sequencia);
			String t = TesteDoDiretor.ultimoTitulo(level, j.getUUID());
			ajudante.assertTrue(t == null || !t.startsWith("fim"), "o título da noite sobrevivida saiu com o Pacífico: " + t);
			sair(ajudante, j);
			relogio(level, relogioAntes);
			ajudante.succeed();
		});
	}

	/** O título nas bordas: nada às 12.995; "Noite 1" depois das 13.000; nada às 23.452; "Noite 1 sobrevivida — recorde: 1" depois das 23.459. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v5_titulo", timeoutTicks = 200)
	public void oTituloNasBordas(GameTestHelper ajudante) {
		ServerLevel level = ajudante.getLevel();
		long relogioAntes = level.getDayTime();
		long dia = diaNovo(level);
		relogio(level, dia + 12_990L);
		ServerPlayer j = jogador(ajudante, new BlockPos(1, 1, 1));
		EstadoDaNoite.Jogador ej = TesteDoDiretor.jogador(level, j.getUUID());
		ajudante.onEachTick(() -> TesteDoDiretor.tique(level));
		ajudante.runAfterDelay(4, () -> ajudante.assertTrue(TesteDoDiretor.ultimoTitulo(level, j.getUUID()) == null,
				"um título antes das 13.000: " + TesteDoDiretor.ultimoTitulo(level, j.getUUID())));
		ajudante.runAfterDelay(16, () -> {
			String t = TesteDoDiretor.ultimoTitulo(level, j.getUUID());
			ajudante.assertTrue("comeco 1".equals(t), "o título das 13.000: " + t);
			TesteDoDiretor.abrirNoite(level, j);
			relogio(level, dia + 23_440L);
			TesteDoDiretor.presencaCheia(level, j.getUUID());
		});
		ajudante.runAfterDelay(28, () -> ajudante.assertTrue("comeco 1".equals(TesteDoDiretor.ultimoTitulo(level, j.getUUID())),
				"o título do fim antes das 23.459: " + TesteDoDiretor.ultimoTitulo(level, j.getUUID())));
		ajudante.runAfterDelay(50, () -> {
			String t = TesteDoDiretor.ultimoTitulo(level, j.getUUID());
			ajudante.assertTrue("fim 1 1".equals(t), "o título das 23.459: " + t);
			ajudante.assertTrue(ej.sequencia == 1 && ej.recorde == 1, "a sequência e o recorde: " + ej.sequencia + ", " + ej.recorde);
			ajudante.assertTrue(ej.degrau == 2, "o degrau depois da noite contada: " + ej.degrau);
			sair(ajudante, j);
			relogio(level, relogioAntes);
			ajudante.succeed();
		});
	}

	/**
	 * "Ela voltou": a criatura atordoada a ≤ 32 blocos volta a andar, e o jogador ganha a conquista. De NOITE (o relógio às 18.000, num lote só
	 * dele): o sol da V4 enterra a criatura de dia em qualquer mundo (a regra do integrador, 20/11/2026 ~03:35).
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v5_ela_voltou", timeoutTicks = 400)
	public void aConquistaElaVoltou(GameTestHelper ajudante) {
		ServerLevel level = ajudante.getLevel();
		long relogioAntes = level.getDayTime();
		relogio(level, diaNovo(level) + 18_000L);
		ServerPlayer j = jogador(ajudante, new BlockPos(1, 1, 1));
		// com a caça da V4, ela persegue e bate: a Resistência V mantém o jogador do teste vivo
		j.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 2_000, 4, false, false));
		CriaturaDoVirus c = GameTestsV0.criatura(ajudante, new BlockPos(1, 1, 6), 0xA1FA_0510L);
		Advancement conquista = level.getServer().getAdvancements().getAdvancement(DevilsDenCriaturas.id("noite/ela_voltou"));
		ajudante.assertTrue(conquista != null, "a conquista noite/ela_voltou não carregou");
		ajudante.runAfterDelay(25, () -> {
			// a barra inteira menos meio ponto: o atordoado ACUMULADO da V4 (4 a 8 s caída e o levantar); o de ≥ 40 seria o grande (15 a 30 s fora)
			c.hurt(level.damageSources().playerAttack(j), (float) CriaturaDoVirus.VIDA - 0.5F);
			ajudante.assertTrue(c.fase() == Fase.ATORDOADA, "não ficou atordoada: " + c.fase());
			ajudante.assertFalse(j.getAdvancements().getOrStartProgress(conquista).isDone(), "a conquista antes de ela levantar");
		});
		ajudante.succeedWhen(() -> {
			ajudante.assertTrue(c.isAlive() && (c.fase() == Fase.CACA || c.fase() == Fase.PROCURA || c.fase() == Fase.ESPREITA),
					"ainda não voltou a andar: " + c.fase());
			ajudante.assertTrue(j.getAdvancements().getOrStartProgress(conquista).isDone(), "ela levantou e a conquista não veio");
			sair(ajudante, j);
			c.discard();
			relogio(level, relogioAntes);
		});
	}

	// ---------------------------------------------------------------- a graça, o kit, o que cai de noite

	/** A graça: o jogador pego de noite; a criatura dele se enterra; a noite não é sobrevivida, e a seguinte vem um degrau abaixo. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v5_graca", timeoutTicks = 200)
	public void aGracaEnterraEDesceUmDegrau(GameTestHelper ajudante) {
		ServerLevel level = ajudante.getLevel();
		long relogioAntes = level.getDayTime();
		long dia = diaNovo(level);
		relogio(level, dia + 17_000L);
		ServerPlayer j = jogador(ajudante, new BlockPos(1, 1, 1));
		EstadoDaNoite.Jogador ej = TesteDoDiretor.jogador(level, j.getUUID());
		ej.degrau = 5;
		TesteDoDiretor.abrirNoite(level, j);
		CriaturaDoVirus c = TesteDoDiretor.porCacadora(level, j, ajudante.absolutePos(new BlockPos(1, 1, 9)));
		ajudante.assertTrue(c != null, "o diretor não pôs a criatura");
		ajudante.onEachTick(() -> TesteDoDiretor.tique(level));
		ajudante.runAfterDelay(5, () -> {
			TesteDoDiretor.pego(level, j);
			ajudante.assertTrue(ej.pego, "o pego não marcou");
			ajudante.assertTrue(c.fase() == Fase.ENTERRANDO || c.fase() == Fase.EMERGINDO || c.isRemoved(), "a dele não se enterrou: " + c.fase());
		});
		ajudante.runAfterDelay(80, () -> {
			ajudante.assertTrue(c.isRemoved(), "a dele ainda no mundo: " + c.fase());
			relogio(level, dia + 23_440L);
			TesteDoDiretor.presencaCheia(level, j.getUUID());
		});
		ajudante.runAfterDelay(120, () -> {
			ajudante.assertTrue(ej.fechada, "a noite não fechou");
			ajudante.assertTrue(ej.sequencia == 0, "a sequência andou com o pego: " + ej.sequencia);
			ajudante.assertTrue(ej.degrau == 4, "a noite seguinte não veio um degrau abaixo: " + ej.degrau);
			sair(ajudante, j);
			relogio(level, relogioAntes);
			ajudante.succeed();
		});
	}

	/** O kit da 1ª noite: 4 tochas e 2 pães, uma vez só. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v5_kit")
	public void oKitUmaVezSo(GameTestHelper ajudante) {
		ServerLevel level = ajudante.getLevel();
		ServerPlayer j = jogador(ajudante, new BlockPos(1, 1, 1));
		EstadoDaNoite.Jogador ej = TesteDoDiretor.jogador(level, j.getUUID());
		ajudante.assertTrue(KitDaPrimeiraNoite.darSeFalta(j, ej), "o kit não saiu na 1ª vez");
		ajudante.assertTrue(j.getInventory().countItem(Items.TORCH) == 4, "as tochas: " + j.getInventory().countItem(Items.TORCH));
		ajudante.assertTrue(j.getInventory().countItem(Items.BREAD) == 2, "os pães: " + j.getInventory().countItem(Items.BREAD));
		ajudante.assertFalse(KitDaPrimeiraNoite.darSeFalta(j, ej), "o kit saiu duas vezes");
		ajudante.assertTrue(j.getInventory().countItem(Items.TORCH) == 4, "tochas a mais: " + j.getInventory().countItem(Items.TORCH));
		sair(ajudante, j);
		ajudante.succeed();
	}

	/** O que cai de noite dura até o dia: o item que acabou de cair ganha o setExtendedLifetime (a idade negativa). */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v5_itens")
	public void oQueCaiDeNoiteDuraAteODia(GameTestHelper ajudante) {
		ServerLevel level = ajudante.getLevel();
		ItemEntity item = ajudante.spawnItem(Items.BREAD, new BlockPos(2, 2, 2));
		BlockPos p = ajudante.absolutePos(new BlockPos(2, 2, 2));
		int n = MorteNaNoite.estenderItens(level, new AABB(p));
		ajudante.assertTrue(n >= 1, "nenhum item estendido");
		ajudante.assertTrue(item.getAge() < 0, "a idade não ficou negativa: " + item.getAge());
		ajudante.succeed();
	}

	// ---------------------------------------------------------------- os comandos e os dados

	/** O /dd criatura tem os 4 subcomandos da V5 debaixo da raiz. */
	@GameTest(template = EMPTY_STRUCTURE)
	public void osComandosDaV5(GameTestHelper ajudante) {
		CommandNode<CommandSourceStack> raiz = ajudante.getLevel().getServer().getCommands().getDispatcher().getRoot().getChild("dd")
				.getChild("criatura");
		ajudante.assertTrue(raiz != null, "não há o /dd criatura");
		for (String sub : List.of("registrar", "diretor", "noite", "encenar")) {
			ajudante.assertTrue(raiz.getChild(sub) != null, "/dd criatura " + sub + " sumiu");
		}
		ajudante.succeed();
	}

	/** As 8 conquistas da aba "Devils Den" carregaram (o JSON e os critérios nossos). */
	@GameTest(template = EMPTY_STRUCTURE)
	public void asConquistasCarregam(GameTestHelper ajudante) {
		MinecraftServer servidor = ajudante.getLevel().getServer();
		for (String nome : CONQUISTAS) {
			ajudante.assertTrue(servidor.getAdvancements().getAdvancement(DevilsDenCriaturas.id("noite/" + nome)) != null,
					"a conquista noite/" + nome + " não carregou");
		}
		ajudante.succeed();
	}
}
