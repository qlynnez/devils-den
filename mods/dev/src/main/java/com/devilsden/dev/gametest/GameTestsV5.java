package com.devilsden.dev.gametest;

import java.util.List;
import java.util.Locale;

import com.devilsden.criaturas.DevilsDenCriaturas;
import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.entidade.Ordem;
import com.devilsden.criaturas.genoma.Assinaturas;
import com.devilsden.criaturas.genoma.Genomas;
import com.devilsden.criaturas.genoma.Temperamentos.Temperamento;
import com.devilsden.criaturas.noite.ContextoDaNoite;
import com.devilsden.criaturas.noite.DiretorDaNoite;
import com.devilsden.criaturas.noite.EstadoDaNoite;
import com.devilsden.criaturas.noite.JanelaDaNoite;
import com.devilsden.criaturas.noite.KitDaPrimeiraNoite;
import com.devilsden.criaturas.noite.MenteDaNoite.Vaga;
import com.devilsden.criaturas.noite.MorteNaNoite;
import com.devilsden.criaturas.noite.ParametrosDaNoite;
import com.devilsden.criaturas.noite.TesteDaEncenacao;
import com.devilsden.criaturas.noite.TesteDoDiretor;
import com.devilsden.nucleo.som.Material;
import com.devilsden.nucleo.som.SonsDosMateriais;
import com.mojang.brigadier.tree.CommandNode;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.advancements.Advancement;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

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
 * <p>
 * Os dos consertos da revisão independente (21/11/2026), cada um no seu lote: quem sai do jogo de noite leva as dele; o relógio que volta
 * reabre a noite; a queda longe dela não dá a graça, e a morte fugindo dela dá; em grupo, a que o pegou se enterra; a mente sai no fim da
 * noite; a encenação na luz e perto do fogo serve (a Q50 b, desde 26/11/2026; antes, nunca na luz nem no fogo); o vidro da S0 soa como os
 * cacos.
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

	/** A Resistência V: com a caça da V4, ela persegue e bate; o jogador do teste fica vivo. */
	static void resistente(ServerPlayer j) {
		j.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 4_000, 4, false, false));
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
		// a rede do tempo esgotado (22/11/2026, a higiene dos GameTests): no teste que falha por tempo, o jogador e a criatura saem e o relógio
		// volta; solta, a criatura caçaria o jogador de teste de outro lote
		ajudante.runAfterDelay(398, () -> {
			sair(ajudante, j);
			c.discard();
			relogio(level, relogioAntes);
		});
		Advancement conquista = level.getServer().getAdvancements().getAdvancement(DevilsDenCriaturas.id("noite/ela_voltou"));
		if (conquista == null) {
			sair(ajudante, j);
			c.discard();
			relogio(level, relogioAntes);
			ajudante.fail("a conquista noite/ela_voltou não carregou");
			return;
		}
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

	// ---------------------------------------------------------------- os consertos da revisão independente (21/11/2026)

	/**
	 * Dois jogadores de noite, cada um com a sua caçadora; um sai do jogo (o caminho de verdade: o {@code onDisconnect} da conexão, que
	 * dispara o {@code DISCONNECT} do Fabric): a dele se enterra e sai do mundo, a do outro segue (o achado 1 de "criatura-nucleo"). A mente
	 * de quem saiu fica durante a noite (ele pode voltar).
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v5_saiu", timeoutTicks = 300)
	public void quemSaiDeNoiteLevaAsDele(GameTestHelper ajudante) {
		ServerLevel level = ajudante.getLevel();
		long relogioAntes = level.getDayTime();
		relogio(level, diaNovo(level) + 18_000L);
		ServerPlayer a = jogador(ajudante, new BlockPos(1, 1, 1));
		ServerPlayer b = jogador(ajudante, new BlockPos(4, 1, 1));
		resistente(a);
		resistente(b);
		TesteDoDiretor.abrirNoite(level, a);
		TesteDoDiretor.abrirNoite(level, b);
		CriaturaDoVirus ca = TesteDoDiretor.porCacadora(level, a, ajudante.absolutePos(new BlockPos(1, 1, 9)));
		CriaturaDoVirus cb = TesteDoDiretor.porCacadora(level, b, ajudante.absolutePos(new BlockPos(4, 1, 9)));
		ajudante.assertTrue(ca != null && cb != null, "o diretor não pôs as duas");
		ajudante.onEachTick(() -> TesteDoDiretor.tique(level));
		ajudante.runAfterDelay(30, () -> {
			ajudante.assertTrue(TesteDoDiretor.plano(level, a.getUUID()) != null, "a mente de quem vai sair não existia");
			a.connection.onDisconnect(Component.literal("o GameTest"));
			ajudante.assertTrue(ca.isRemoved() || ca.fase() == Fase.ENTERRANDO, "a de quem saiu não se enterrou: " + ca.fase());
			ajudante.assertFalse(cb.isRemoved() || cb.fase() == Fase.ENTERRANDO, "a do outro se enterrou junto: " + cb.fase());
			ajudante.assertTrue(TesteDoDiretor.plano(level, a.getUUID()) != null, "a mente de quem saiu de noite não ficou");
		});
		ajudante.runAfterDelay(120, () -> {
			ajudante.assertTrue(ca.isRemoved(), "a de quem saiu ainda no mundo: " + ca.fase());
			ajudante.assertTrue(!cb.isRemoved() && cb.fase() != Fase.ENTERRANDO, "a do outro saiu do mundo: " + cb.fase());
			TesteDoDiretor.esquecer(level, a.getUUID());
			sair(ajudante, b);
			cb.discard();
			relogio(level, relogioAntes);
			ajudante.succeed();
		});
	}

	/**
	 * O relógio que VOLTA (o /time set do 1.20.1 é absoluto: o day vai ao dia 0; o achado 0 de "diretor-da-noite"): a noite fecha e conta;
	 * o relógio volta à manhã do mesmo dia SEM o esquecerRelogio (o diretor vê o salto para trás); a noite que vem, do mesmo número, abre de
	 * novo, conta, e a PRINCIPAL nasce com a semente nova (a já vista não volta).
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v5_relogio_volta", timeoutTicks = 300)
	public void oRelogioQueVoltaReabreANoite(GameTestHelper ajudante) {
		ServerLevel level = ajudante.getLevel();
		long relogioAntes = level.getDayTime();
		long dia = diaNovo(level);
		relogio(level, dia + 18_000L);
		ServerPlayer j = jogador(ajudante, new BlockPos(1, 1, 1));
		resistente(j);
		EstadoDaNoite.Jogador ej = TesteDoDiretor.jogador(level, j.getUUID());
		TesteDoDiretor.abrirNoite(level, j);
		int abertas = ej.noitesAbertas;
		CriaturaDoVirus c1 = TesteDoDiretor.porCacadora(level, j, ajudante.absolutePos(new BlockPos(1, 1, 9)));
		ajudante.assertTrue(c1 != null, "o diretor não pôs a criatura");
		long s1 = c1.getSemente();
		long a1 = Assinaturas.de(c1.genoma());
		// ele a viu (a memória da V2)
		ej.memoria.viu(a1);
		ajudante.onEachTick(() -> TesteDoDiretor.tique(level));
		ajudante.runAfterDelay(5, () -> {
			c1.discard();
			relogio(level, dia + 23_440L);
			TesteDoDiretor.presencaCheia(level, j.getUUID());
		});
		ajudante.runAfterDelay(40, () -> {
			ajudante.assertTrue(ej.fechada && ej.sequencia == 1, "a 1ª noite não fechou contada: " + ej.sequencia);
			// o /time set day: o relógio volta à manhã do dia da noite que fechou, sem o esquecerRelogio
			level.setDayTime(dia + 1_000L);
		});
		ajudante.runAfterDelay(46, () -> {
			ajudante.assertTrue(ej.diaDaConta == Long.MIN_VALUE, "a conta fechada não se esqueceu: a noite que vem não abriria (" + ej.diaDaConta + ")");
			relogio(level, dia + 18_000L);
			TesteDoDiretor.abrirNoite(level, j);
			ajudante.assertTrue(!ej.fechada && ej.diaDaConta == JanelaDaNoite.noite(dia + 18_000L), "a noite do mesmo número não abriu de novo");
			ajudante.assertTrue(ej.noitesAbertas == abertas + 1, "a noite reaberta não contou como noite do calendário: " + ej.noitesAbertas);
			CriaturaDoVirus c2 = TesteDoDiretor.porCacadora(level, j, ajudante.absolutePos(new BlockPos(1, 1, 9)));
			ajudante.assertTrue(c2 != null, "o diretor não pôs a criatura da noite reaberta");
			ajudante.assertTrue(c2.getSemente() != s1, "a PRINCIPAL repetiu a semente da noite de antes: " + s1);
			ajudante.assertTrue(Assinaturas.de(c2.genoma()) != a1, "a criatura já vista voltou");
			c2.discard();
			relogio(level, dia + 23_440L);
			TesteDoDiretor.presencaCheia(level, j.getUUID());
		});
		ajudante.runAfterDelay(85, () -> {
			ajudante.assertTrue(ej.fechada && ej.sequencia == 2, "a noite reaberta não contou: a sequência " + ej.sequencia);
			String t = TesteDoDiretor.ultimoTitulo(level, j.getUUID());
			ajudante.assertTrue("fim 2 2".equals(t), "o título da noite reaberta: " + t);
			sair(ajudante, j);
			relogio(level, relogioAntes);
			ajudante.succeed();
		});
	}

	/**
	 * A queda longe dela (o achado 2 de "diretor-da-noite"): a graça é só quando ELA o pega. Sem criatura caçando por perto, a morte de noite
	 * não dá a graça: a caçada segue, o degrau não desce; a sequência zera, e a noite não sai como sobrevivida.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v5_queda", timeoutTicks = 200)
	public void aQuedaLongeDelaNaoDaAGraca(GameTestHelper ajudante) {
		ServerLevel level = ajudante.getLevel();
		long relogioAntes = level.getDayTime();
		long dia = diaNovo(level);
		relogio(level, dia + 17_000L);
		ServerPlayer j = jogador(ajudante, new BlockPos(1, 1, 1));
		EstadoDaNoite.Jogador ej = TesteDoDiretor.jogador(level, j.getUUID());
		ej.degrau = 4;
		ej.sequencia = 3;
		ej.recorde = 3;
		TesteDoDiretor.abrirNoite(level, j);
		ajudante.onEachTick(() -> TesteDoDiretor.tique(level));
		ajudante.runAfterDelay(5, () -> {
			TesteDoDiretor.morreu(level, j, level.damageSources().fall());
			ajudante.assertFalse(ej.pego, "a queda longe dela deu a graça");
			ajudante.assertFalse(DiretorDaNoite.emGraca(level, j.getUUID()), "a queda longe dela pôs o jogador na graça");
			ajudante.assertTrue(ej.morreu, "a morte de noite não ficou marcada");
			ajudante.assertTrue(ej.sequencia == 0, "a morte não zerou a sequência: " + ej.sequencia);
			relogio(level, dia + 23_440L);
			TesteDoDiretor.presencaCheia(level, j.getUUID());
		});
		ajudante.runAfterDelay(45, () -> {
			ajudante.assertTrue(ej.fechada, "a noite não fechou");
			ajudante.assertTrue(ej.degrau >= 4, "o degrau desceu sem ela: " + ej.degrau);
			String t = TesteDoDiretor.ultimoTitulo(level, j.getUUID());
			ajudante.assertTrue(t == null || !t.startsWith("fim"), "a noite em que ele morreu saiu como sobrevivida: " + t);
			ajudante.assertTrue(ej.sequencia == 0, "a sequência andou na noite da morte: " + ej.sequencia);
			sair(ajudante, j);
			relogio(level, relogioAntes);
			ajudante.succeed();
		});
	}

	/** A morte fugindo dela (a queda, com a caçadora na CAÇA atrás dele a < 16): a fonte vem sem a criatura, e a graça vale. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v5_fuga", timeoutTicks = 200)
	public void aMorteFugindoDelaDaAGraca(GameTestHelper ajudante) {
		ServerLevel level = ajudante.getLevel();
		long relogioAntes = level.getDayTime();
		relogio(level, diaNovo(level) + 17_000L);
		ServerPlayer j = jogador(ajudante, new BlockPos(1, 1, 1));
		resistente(j);
		EstadoDaNoite.Jogador ej = TesteDoDiretor.jogador(level, j.getUUID());
		TesteDoDiretor.abrirNoite(level, j);
		CriaturaDoVirus c = TesteDoDiretor.porCacadora(level, j, ajudante.absolutePos(new BlockPos(1, 1, 9)));
		ajudante.assertTrue(c != null, "o diretor não pôs a criatura");
		ajudante.onEachTick(() -> TesteDoDiretor.tique(level));
		ajudante.runAfterDelay(60, () -> {
			// ela o caça (depois de sair da terra): a ordem e o alvo no mesmo tique da morte, sem depender da percepção da V4
			c.setTarget(j);
			c.ordenar(Ordem.CACAR);
			ajudante.assertTrue(c.fase() == Fase.CACA && c.getTarget() == j && c.distanceTo(j) < 16.0, "ela não estava caçando por perto: " + c.fase()
					+ " a " + c.distanceTo(j));
			TesteDoDiretor.morreu(level, j, level.damageSources().fall());
			ajudante.assertTrue(ej.pego, "a morte fugindo dela não deu a graça");
			ajudante.assertTrue(DiretorDaNoite.emGraca(level, j.getUUID()), "o jogador pego não está na graça");
			ajudante.assertTrue(c.isRemoved() || c.fase() == Fase.ENTERRANDO, "a dele não se enterrou: " + c.fase());
		});
		ajudante.runAfterDelay(140, () -> {
			ajudante.assertTrue(c.isRemoved(), "a dele ainda no mundo: " + c.fase());
			sair(ajudante, j);
			relogio(level, relogioAntes);
			ajudante.succeed();
		});
	}

	/**
	 * Em grupo, a graça protege quem morreu (o achado 3 de "diretor-da-noite"): a caçadora de A troca o alvo para B e o mata; a graça de B
	 * enterra também a de A (a que o pegou), e B fica na graça ({@code DiretorDaNoite.emGraca}: a V4 o pula ao escolher alvo novo). A não
	 * entra na graça.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v5_graca_grupo", timeoutTicks = 200)
	public void emGrupoAGracaEnterraAQueOPegou(GameTestHelper ajudante) {
		ServerLevel level = ajudante.getLevel();
		long relogioAntes = level.getDayTime();
		relogio(level, diaNovo(level) + 17_000L);
		ServerPlayer a = jogador(ajudante, new BlockPos(1, 1, 1));
		ServerPlayer b = jogador(ajudante, new BlockPos(4, 1, 1));
		resistente(a);
		resistente(b);
		EstadoDaNoite.Jogador ea = TesteDoDiretor.jogador(level, a.getUUID());
		EstadoDaNoite.Jogador eb = TesteDoDiretor.jogador(level, b.getUUID());
		TesteDoDiretor.abrirNoite(level, a);
		TesteDoDiretor.abrirNoite(level, b);
		CriaturaDoVirus ca = TesteDoDiretor.porCacadora(level, a, ajudante.absolutePos(new BlockPos(1, 1, 9)));
		ajudante.assertTrue(ca != null, "o diretor não pôs a de A");
		ajudante.onEachTick(() -> TesteDoDiretor.tique(level));
		ajudante.runAfterDelay(10, () -> {
			// ela perdeu A de vista e achou B
			ca.setTarget(b);
			TesteDoDiretor.morreu(level, b, level.damageSources().mobAttack(ca));
			ajudante.assertTrue(eb.pego, "B, morto pela de A, sem a graça");
			ajudante.assertTrue(DiretorDaNoite.emGraca(level, b.getUUID()), "B pego e fora da graça");
			ajudante.assertFalse(ea.pego || DiretorDaNoite.emGraca(level, a.getUUID()), "A entrou na graça pela morte de B");
			ajudante.assertTrue(ca.isRemoved() || ca.fase() == Fase.ENTERRANDO, "a de A, que pegou B, não se enterrou: " + ca.fase());
		});
		ajudante.runAfterDelay(100, () -> {
			ajudante.assertTrue(ca.isRemoved(), "a que pegou B ainda no mundo: " + ca.fase());
			sair(ajudante, a);
			sair(ajudante, b);
			relogio(level, relogioAntes);
			ajudante.succeed();
		});
	}

	/** A mente sai com a noite (o achado 8 de "diretor-da-noite"): existe de noite; depois das 23.459, nenhuma (nem refeita no mesmo tique). */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v5_mente_sai", timeoutTicks = 200)
	public void aMenteSaiNoFimDaNoite(GameTestHelper ajudante) {
		ServerLevel level = ajudante.getLevel();
		long relogioAntes = level.getDayTime();
		long dia = diaNovo(level);
		relogio(level, dia + 23_400L);
		ServerPlayer j = jogador(ajudante, new BlockPos(1, 1, 1));
		EstadoDaNoite.Jogador ej = TesteDoDiretor.jogador(level, j.getUUID());
		TesteDoDiretor.abrirNoite(level, j);
		ajudante.onEachTick(() -> TesteDoDiretor.tique(level));
		ajudante.runAfterDelay(25, () -> ajudante.assertTrue(TesteDoDiretor.plano(level, j.getUUID()) != null, "sem a mente de noite"));
		ajudante.runAfterDelay(100, () -> {
			ajudante.assertTrue(ej.fechada, "a noite não fechou");
			ajudante.assertTrue(TesteDoDiretor.plano(level, j.getUUID()) == null, "a mente ficou depois do fim da noite");
			sair(ajudante, j);
			relogio(level, relogioAntes);
			ajudante.succeed();
		});
	}

	/**
	 * A ENCENAÇÃO NA LUZ E PERTO DO FOGO SERVE (a Q50 (b) do dono, 22/11/2026: "a cena no fogo volta"; a J4, 26/11/2026; antes, de 21/11, o
	 * {@code aEncenacaoNuncaNaLuzNemNoFogo}, invertido aqui): o mesmo lugar à vista serve no escuro; com a fogueira acesa no raio dela (a 5,7
	 * blocos, na diagonal: a luz ali é 7) serve, "perto do fogo", e a nota sobe o NOTA_PERTO_DO_FOGO; com a luz de bloco ≥ 8 da pedra luminosa (a 2 blocos)
	 * serve, sem o fogo; com a tocha acesa a 2 blocos (a D8 (1)), serve "perto do fogo"; de novo no escuro, a nota de antes. A B4: a caçada
	 * segue só no escuro (o mesmo lugar serve a ela no escuro e não na luz da pedra luminosa nem da tocha).
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v5_encenacao_luz", timeoutTicks = 200)
	public void aEncenacaoNaLuzEPertoDoFogoServe(GameTestHelper ajudante) {
		ServerLevel level = ajudante.getLevel();
		BlockPos base = ajudante.absolutePos(new BlockPos(1, 1, 1));
		// o lugar a 30 blocos, para longe do ponto de nascer do mundo (a encenação nunca a < 24 dele)
		Vec3 fora = Vec3.atCenterOf(base).subtract(Vec3.atCenterOf(level.getSharedSpawnPos())).multiply(1.0, 0.0, 1.0);
		Vec3 dir = fora.lengthSqr() < 1.0 ? new Vec3(1.0, 0.0, 0.0) : fora.normalize();
		BlockPos pes = BlockPos.containing(base.getX() + 0.5 + dir.x * 30.0, base.getY(), base.getZ() + 0.5 + dir.z * 30.0);
		// os chunks do jogador ao lugar (e a fogueira) e ao fim da linha do céu atrás dele (32 blocos além da cabeça, o LugarDeNascer.ceuAtras)
		// ficam carregados durante o teste: a luz, a varredura das fogueiras e o céu se leem neles. Antes, só até o lugar: no trem da junção 34
		// (28/11/2026), o fim da linha caiu num chunk que só passou a ticar depois do t10, e a nota no escuro saiu sem o céu (0, contra os 4
		// perto do fogo no t25)
		BlockPos fimDoCeu = BlockPos.containing(base.getX() + 0.5 + dir.x * 64.0, base.getY() + 1, base.getZ() + 0.5 + dir.z * 64.0);
		int cx0 = Math.min(base.getX(), fimDoCeu.getX()) - 8 >> 4;
		int cx1 = Math.max(base.getX(), fimDoCeu.getX()) + 8 >> 4;
		int cz0 = Math.min(base.getZ(), fimDoCeu.getZ()) - 8 >> 4;
		int cz1 = Math.max(base.getZ(), fimDoCeu.getZ()) + 8 >> 4;
		for (int cx = cx0; cx <= cx1; cx++) {
			for (int cz = cz0; cz <= cz1; cz++) {
				level.setChunkForced(cx, cz, true);
			}
		}
		// o corredor livre do jogador até o lugar, o chão embaixo
		for (int i = 0; i <= 34; i++) {
			int x = Mth.floor(base.getX() + 0.5 + dir.x * i);
			int z = Mth.floor(base.getZ() + 0.5 + dir.z * i);
			for (int dx = -2; dx <= 2; dx++) {
				for (int dz = -2; dz <= 2; dz++) {
					level.setBlockAndUpdate(new BlockPos(x + dx, base.getY() - 1, z + dz), Blocks.STONE.defaultBlockState());
					for (int dy = 0; dy <= 3; dy++) {
						level.setBlockAndUpdate(new BlockPos(x + dx, base.getY() + dy, z + dz), Blocks.AIR.defaultBlockState());
					}
				}
			}
		}
		ServerPlayer j = jogador(ajudante, new BlockPos(1, 1, 1));
		Vec3 olho = j.getEyePosition();
		Vec3 alvo = Vec3.atBottomCenterOf(pes).add(0.0, 1.0, 0.0);
		Vec3 d = alvo.subtract(olho);
		float yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90.0F;
		float pitch = (float) -(Mth.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z)) * Mth.RAD_TO_DEG);
		j.setYRot(yaw);
		j.setYHeadRot(yaw);
		j.yHeadRotO = yaw;
		j.setXRot(pitch);
		BlockPos fogueira = pes.offset(4, 0, 4);
		BlockPos luz = pes.offset(2, 0, 0);
		int[] notaNoEscuro = new int[1];
		// os passos de 15 em 15 tiques depois que todos os chunks forçados ticam (o céu atrás só se lê no chunk que tica)
		ajudante.startSequence().thenWaitUntil(() -> {
			for (int cx = cx0; cx <= cx1; cx++) {
				for (int cz = cz0; cz <= cz1; cz++) {
					ajudante.assertTrue(level.isPositionEntityTicking(new BlockPos(cx * 16 + 8, base.getY(), cz * 16 + 8)), "o chunk " + cx + ", " + cz
							+ " (do jogador ao fim da linha do céu atrás) ainda não tica");
				}
			}
		}).thenExecuteAfter(10, () -> {
			String noEscuro = TesteDoDiretor.lugarDaEncenacao(level, j, pes);
			ajudante.assertTrue(noEscuro != null, "o lugar no escuro, à vista, não serve (o controle do teste)");
			ajudante.assertTrue(!noEscuro.contains("perto do fogo"), "no escuro, perto do fogo: " + noEscuro);
			notaNoEscuro[0] = TesteDaEncenacao.nota(level, j, pes);
			ajudante.assertTrue(TesteDaEncenacao.servePraCacada(level, pes), "no escuro, o lugar não serve à caçada (o controle da B4)");
			level.setBlockAndUpdate(fogueira, Blocks.CAMPFIRE.defaultBlockState());
		}).thenExecuteAfter(15, () -> {
			String noFogo = TesteDoDiretor.lugarDaEncenacao(level, j, pes);
			ajudante.assertTrue(noFogo != null && noFogo.contains(", perto do fogo"), "o lugar no raio da fogueira acesa: " + noFogo);
			int nota = TesteDaEncenacao.nota(level, j, pes);
			ajudante.assertTrue(nota == notaNoEscuro[0] + ParametrosDaNoite.NOTA_PERTO_DO_FOGO, "a nota perto do fogo " + nota + " (no escuro "
					+ notaNoEscuro[0] + ")");
			level.setBlockAndUpdate(fogueira, Blocks.AIR.defaultBlockState());
			level.setBlockAndUpdate(luz, Blocks.GLOWSTONE.defaultBlockState());
		}).thenExecuteAfter(15, () -> {
			String naLuz = TesteDoDiretor.lugarDaEncenacao(level, j, pes);
			ajudante.assertTrue(naLuz != null && !naLuz.contains("perto do fogo"), "o lugar na luz de bloco " + level.getBrightness(
					net.minecraft.world.level.LightLayer.BLOCK, pes) + ": " + naLuz);
			ajudante.assertTrue(!TesteDaEncenacao.servePraCacada(level, pes), "o lugar na luz da pedra luminosa serviu à caçada (a B4: só no escuro)");
			level.setBlockAndUpdate(luz, Blocks.TORCH.defaultBlockState());
		}).thenExecuteAfter(15, () -> {
			String naTocha = TesteDoDiretor.lugarDaEncenacao(level, j, pes);
			ajudante.assertTrue(naTocha != null && naTocha.contains(", perto do fogo"), "o lugar perto da tocha acesa: " + naTocha);
			ajudante.assertTrue(!TesteDaEncenacao.servePraCacada(level, pes), "o lugar na luz da tocha serviu à caçada (a B4: só no escuro)");
			level.setBlockAndUpdate(luz, Blocks.AIR.defaultBlockState());
		}).thenExecuteAfter(15, () -> {
			ajudante.assertTrue(TesteDoDiretor.lugarDaEncenacao(level, j, pes) != null, "de novo no escuro, o lugar não serve");
			ajudante.assertTrue(TesteDaEncenacao.nota(level, j, pes) == notaNoEscuro[0], "de novo no escuro, a nota mudou");
			for (int cx = cx0; cx <= cx1; cx++) {
				for (int cz = cz0; cz <= cz1; cz++) {
					level.setChunkForced(cx, cz, false);
				}
			}
			sair(ajudante, j);
			ajudante.succeed();
		});
	}

	/**
	 * O vidro da S0 (o {@code SonsDosMateriais.VIDRO}: os cacos de vidro, as garrafas, o balcão de vidro, o box, os espelhos) soa como "os
	 * cacos" nos sinais do diretor, como o vidro do jogo (o achado 2 do pedaço "som"). Todo estado de bloco com ele, fora as portas das tags
	 * do jogo (elas rangem pelo que são, antes do som); a porta giratória da 4R não está nelas e entra.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void oVidroDaS0SoaComoOsCacos(GameTestHelper ajudante) {
		ajudante.assertTrue("os cacos".equals(TesteDoDiretor.toque(Blocks.GLASS.defaultBlockState())), "o vidro do jogo não soa os cacos");
		int vidros = 0;
		for (Block bloco : BuiltInRegistries.BLOCK) {
			for (BlockState estado : bloco.getStateDefinition().getPossibleStates()) {
				// as portas, os alçapões e os portões das tags do jogo (#minecraft:doors, #trapdoors, #fence_gates) rangem pelo que são, antes do
				// som: ficam de fora; a porta giratória da 4R não está na tag (é uma PecaDaRua3, com o vidro da S0): soa os cacos e entra no teste
				if (estado.is(BlockTags.DOORS) || estado.is(BlockTags.TRAPDOORS) || estado.is(BlockTags.FENCE_GATES)) {
					continue;
				}
				if (estado.getSoundType() == SonsDosMateriais.tipo(Material.VIDRO)) {
					vidros++;
					String t = TesteDoDiretor.toque(estado);
					ajudante.assertTrue("os cacos".equals(t), "o vidro da S0 em " + estado + " soa: " + t);
				}
			}
		}
		ajudante.assertTrue(vidros > 0, "nenhum bloco com o vidro da S0 (o SonsDosMateriais.VIDRO)");
		ajudante.succeed();
	}

	/** A 1ª semente a partir de {@code sal} cuja criatura é (ou não é) a silenciosa. */
	static long sementeSilenciosa(boolean silenciosa, long sal) {
		for (long k = sal;; k++) {
			long s = Genomas.mistura(k);
			if ((Genomas.sortear(s).temperamento() == Temperamento.SILENCIOSA) == silenciosa) {
				return s;
			}
		}
	}

	/**
	 * O sinal de verdade nunca no lugar da silenciosa (a V6 achou ao consertar os sons dela, 21/11/2026): com a silenciosa na vaga dele, 20
	 * sinais caem longe dela (ao acaso em volta do jogador, a 16 a 40 blocos); com uma que soa no mesmo lugar, o sinal vai no lugar dela,
	 * como sempre.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v5_sinal_silenciosa", timeoutTicks = 200)
	public void oSinalNuncaNoLugarDaSilenciosa(GameTestHelper ajudante) {
		ServerLevel level = ajudante.getLevel();
		long relogioAntes = level.getDayTime();
		relogio(level, diaNovo(level) + 17_000L);
		ServerPlayer j = jogador(ajudante, new BlockPos(1, 1, 1));
		resistente(j);
		TesteDoDiretor.abrirNoite(level, j);
		// a semente da vaga principal nesta noite: a silenciosa (o nascer reaproveita o registro da noite)
		EstadoDaNoite.Registro reg = EstadoDaNoite.de(level).registroDaVaga(j.getUUID(), Vaga.PRINCIPAL, JanelaDaNoite.noite(level.getDayTime()),
				() -> sementeSilenciosa(true, 0x5113_0001L));
		BlockPos lugar = ajudante.absolutePos(new BlockPos(1, 1, 9));
		CriaturaDoVirus c = TesteDoDiretor.porCacadora(level, j, lugar);
		ajudante.assertTrue(c != null && c.silenciosa(), "a criatura da vaga não é a silenciosa");
		for (int i = 0; i < 20; i++) {
			Vec3 centro = TesteDoDiretor.sinal(level, j);
			ajudante.assertTrue(centro.distanceTo(c.position()) > 2.0, "o sinal no lugar da silenciosa: " + centro);
		}
		c.discard();
		// a que soa, no mesmo lugar: o sinal vai nela
		reg.semente = sementeSilenciosa(false, 0x5113_0002L);
		CriaturaDoVirus d = TesteDoDiretor.porCacadora(level, j, lugar);
		ajudante.assertTrue(d != null && !d.silenciosa(), "a criatura que soa não nasceu");
		Vec3 nela = TesteDoDiretor.sinal(level, j);
		ajudante.assertTrue(nela.distanceTo(d.position()) < 0.01, "o sinal de verdade fora da criatura que soa: " + nela);
		d.discard();
		sair(ajudante, j);
		relogio(level, relogioAntes);
		ajudante.succeed();
	}

	// ---------------------------------------------------------------- a reverificação (21/11/2026, a 2ª onda)

	/**
	 * O /time set night marca a noite (ela não conta); o /time set day depois volta ao dia e ESQUECE a marca: a noite do mesmo número que vem,
	 * jogada do começo, abre sem o salto e conta (a reverificação, N17; antes, toda noite 0 depois disso nascia como salto). Sem o
	 * presencaCheia, que zera o salto: a presença se põe direto.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v5_salto_esquece", timeoutTicks = 200)
	public void aNoiteDepoisDoTimeSetDayConta(GameTestHelper ajudante) {
		ServerLevel level = ajudante.getLevel();
		long relogioAntes = level.getDayTime();
		long dia = diaNovo(level);
		relogio(level, dia + 6_000L);
		ServerPlayer j = jogador(ajudante, new BlockPos(1, 1, 1));
		EstadoDaNoite.Jogador ej = TesteDoDiretor.jogador(level, j.getUUID());
		ajudante.onEachTick(() -> TesteDoDiretor.tique(level));
		// o /time set night (sem o esquecerRelogio: o diretor vê o pulo para dentro da noite)
		ajudante.runAfterDelay(3, () -> level.setDayTime(dia + 13_500L));
		// o /time set day (o relógio volta para a manhã do mesmo dia)
		ajudante.runAfterDelay(30, () -> level.setDayTime(dia + 1_000L));
		ajudante.runAfterDelay(35, () -> {
			// a noite chega sem comando (o relógio do teste); a conta abre
			relogio(level, dia + 18_000L);
			TesteDoDiretor.abrirNoite(level, j);
			ajudante.assertTrue(!ej.fechada && ej.diaDaConta == JanelaDaNoite.noite(dia + 18_000L), "a noite não abriu");
			ajudante.assertFalse(ej.salto, "a noite depois do /time set day nasceu como salto (não contaria)");
			ej.presenca = ParametrosDaNoite.TIQUES_DA_NOITE;
			relogio(level, dia + 23_440L);
		});
		ajudante.runAfterDelay(75, () -> {
			ajudante.assertTrue(ej.fechada, "a noite não fechou");
			String t = TesteDoDiretor.ultimoTitulo(level, j.getUUID());
			ajudante.assertTrue(t != null && t.startsWith("fim"), "a noite jogada do começo não contou: " + t);
			sair(ajudante, j);
			relogio(level, relogioAntes);
			ajudante.succeed();
		});
	}

	/**
	 * O relógio que volta DENTRO da noite aberta (o /time set 13.000 às 14.000) não fecha nem reabre a conta: as noites abertas, a atração, a
	 * graça e a semente da noite ficam, e a noite segue sem contar (a reverificação, N8 e N18; antes, cada volta somava +1 às noites abertas e
	 * à atração, apagava a graça e trocava a semente: duas voltas levavam a silenciosa à 1ª noite).
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v5_volta_dentro", timeoutTicks = 200)
	public void aVoltaDentroDaNoiteNaoReabre(GameTestHelper ajudante) {
		ServerLevel level = ajudante.getLevel();
		long relogioAntes = level.getDayTime();
		long dia = diaNovo(level);
		relogio(level, dia + 14_000L);
		ServerPlayer j = jogador(ajudante, new BlockPos(1, 1, 1));
		EstadoDaNoite.Jogador ej = TesteDoDiretor.jogador(level, j.getUUID());
		TesteDoDiretor.abrirNoite(level, j);
		long noite = JanelaDaNoite.noite(dia + 14_000L);
		EstadoDaNoite.Registro reg = EstadoDaNoite.de(level).registroDaVaga(j.getUUID(), Vaga.PRINCIPAL, noite, () -> 0x0A0BL);
		TesteDoDiretor.pego(level, j);
		int abertas = ej.noitesAbertas;
		int ficou = ej.ficou;
		ajudante.onEachTick(() -> TesteDoDiretor.tique(level));
		// duas voltas dentro da noite (sem o esquecerRelogio)
		ajudante.runAfterDelay(5, () -> level.setDayTime(dia + 13_000L));
		ajudante.runAfterDelay(30, () -> level.setDayTime(dia + 13_000L));
		ajudante.runAfterDelay(60, () -> {
			ajudante.assertTrue(!ej.fechada && ej.diaDaConta == noite, "a conta da noite aberta fechou ou se esqueceu");
			ajudante.assertTrue(ej.noitesAbertas == abertas, "as voltas somaram às noites abertas: " + abertas + " → " + ej.noitesAbertas);
			ajudante.assertTrue(ej.ficou == ficou, "as voltas somaram à atração: " + ficou + " → " + ej.ficou);
			ajudante.assertTrue(ej.pego && DiretorDaNoite.emGraca(level, j.getUUID()), "a graça se apagou");
			ajudante.assertTrue(ej.salto, "a noite das voltas ficou sem o salto (contaria)");
			ajudante.assertTrue(EstadoDaNoite.de(level).registroDaVaga(j.getUUID(), Vaga.PRINCIPAL, noite, () -> 0x0BADL).semente == reg.semente,
					"a semente da noite trocou no meio dela");
			sair(ajudante, j);
			relogio(level, relogioAntes);
			ajudante.succeed();
		});
	}

	/**
	 * O /dd criatura diretor diz o degrau como degrau e mostra a noite do calendário; a escolha da V2 recebe a noite do calendário (a
	 * reverificação, N9: o texto chamava o degrau de "a noite N", e o teste não cobria a linha que liga as duas).
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v5_diretor_texto", timeoutTicks = 100)
	public void oDiretorMostraANoiteDoCalendario(GameTestHelper ajudante) {
		ServerLevel level = ajudante.getLevel();
		long relogioAntes = level.getDayTime();
		relogio(level, diaNovo(level) + 14_000L);
		ServerPlayer j = jogador(ajudante, new BlockPos(1, 1, 1));
		EstadoDaNoite.Jogador ej = TesteDoDiretor.jogador(level, j.getUUID());
		TesteDoDiretor.abrirNoite(level, j);
		ej.noitesAbertas = 2;
		ej.degrau = 4;
		ej.degrauDaNoite = 5;
		String nome = j.getGameProfile().getName();
		String linha = null;
		for (String l : DiretorDaNoite.descrever(level)) {
			if (l.startsWith(nome + ":")) {
				linha = l;
			}
		}
		ajudante.assertTrue(linha != null && linha.contains("degrau 4 (o desta noite 5") && linha.contains("a noite 2 do calendário"),
				"o /dd criatura diretor: " + linha);
		String porque = TesteDoDiretor.escolha(level, j, Vaga.SEGUNDA);
		ajudante.assertTrue(porque.contains("N5 (a noite 2 do jogador)"), "a escolha não recebeu a noite do calendário: " + porque);
		sair(ajudante, j);
		relogio(level, relogioAntes);
		ajudante.succeed();
	}

	// ---------------------------------------------------------------- a 2ª reverificação (21/11/2026, a 3ª onda)

	/**
	 * A volta do relógio DENTRO da noite aberta não estica o aviso (a 2ª reverificação, D9): o diretor anda os prazos da mente com o relógio,
	 * e o que faltava do aviso fica. O aviso forçado (5 s) às 15.000; 1 s depois, o /time set leva o relógio às 13.000 (sem o esquecerRelogio);
	 * o prazo do nascer fica a menos de 5 s do relógio novo (antes, ficava nas 15.100: ~100 s). O GameTest tem o doMobSpawning desligado: a
	 * mente não pede o nascer, e o teste lê o prazo dela.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v5_volta_aviso", timeoutTicks = 120)
	public void aVoltaDentroDaNoiteNaoEsticaOAviso(GameTestHelper ajudante) {
		ServerLevel level = ajudante.getLevel();
		long relogioAntes = level.getDayTime();
		long dia = diaNovo(level);
		relogio(level, dia + 15_000L);
		ServerPlayer j = jogador(ajudante, new BlockPos(1, 1, 1));
		TesteDoDiretor.abrirNoite(level, j);
		String feito = DiretorDaNoite.encenarAgora(level, j, "caca");
		ajudante.assertTrue(feito.startsWith("o aviso"), "o aviso não começou: " + feito);
		ajudante.assertTrue("AVISO".equals(TesteDoDiretor.estadoDaVaga(level, j.getUUID(), Vaga.PRINCIPAL)), "a vaga não está no aviso");
		ajudante.onEachTick(() -> TesteDoDiretor.tique(level));
		ajudante.runAfterDelay(20, () -> level.setDayTime(dia + 13_000L));
		ajudante.runAfterDelay(30, () -> {
			int agora = JanelaDaNoite.relogio(level.getDayTime());
			Integer prazo = TesteDoDiretor.prazoDaVaga(level, j.getUUID(), Vaga.PRINCIPAL);
			ajudante.assertTrue("AVISO".equals(TesteDoDiretor.estadoDaVaga(level, j.getUUID(), Vaga.PRINCIPAL)), "a volta tirou a vaga do aviso");
			ajudante.assertTrue(prazo != null && prazo - agora <= ParametrosDaNoite.AVISO_MIN, String.format(Locale.ROOT,
					"o aviso ficou para %s com o relógio em %d: a volta o esticou", prazo, agora));
			// o piso (a 3ª reverificação): o que faltava do aviso fica; um salto grande demais (o relógio inteiro no lugar da volta) o cortaria
			ajudante.assertTrue(prazo - agora >= ParametrosDaNoite.AVISO_MIN - 2 * ParametrosDaNoite.SEGUNDO, String.format(Locale.ROOT,
					"o aviso ficou para %s com o relógio em %d: a volta o cortou", prazo, agora));
			sair(ajudante, j);
			relogio(level, relogioAntes);
			ajudante.succeed();
		});
	}

	/**
	 * A volta para o crepúsculo (o /time set 12.700 na noite aberta) tira a busca do vulto que rodava (a 4ª reverificação): o vulto já passou
	 * e não se repete, e de 12.600 a 12.999 só a revelação põe criatura. Antes, a busca seguia no tempo do jogo, e o vulto saía da terra às
	 * ~12.70x. A busca começa e o relógio volta no mesmo tique, antes de o diretor rodá-la: sem o conserto, ela fica na lista ou já encenou.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v5_volta_vulto", timeoutTicks = 100)
	public void aVoltaParaOCrepusculoTiraABuscaDoVulto(GameTestHelper ajudante) {
		ServerLevel level = ajudante.getLevel();
		long relogioAntes = level.getDayTime();
		long dia = diaNovo(level);
		relogio(level, dia + 15_000L);
		ServerPlayer j = jogador(ajudante, new BlockPos(1, 1, 1));
		TesteDoDiretor.abrirNoite(level, j);
		ajudante.onEachTick(() -> TesteDoDiretor.tique(level));
		ajudante.runAfterDelay(5, () -> {
			String feito = DiretorDaNoite.encenarAgora(level, j, "vulto");
			ajudante.assertTrue(feito.startsWith("a busca do lugar do vulto"), "a busca do vulto não começou: " + feito);
			ajudante.assertTrue(TesteDoDiretor.buscas(level, j.getUUID(), "VULTO") == 1, "a busca do vulto não está na lista");
			level.setDayTime(dia + 12_700L);
		});
		ajudante.runAfterDelay(30, () -> {
			ajudante.assertTrue(TesteDoDiretor.buscas(level, j.getUUID(), "VULTO") == 0, "a busca do vulto seguiu depois da volta para o crepúsculo");
			ajudante.assertTrue(TesteDoDiretor.criaturasDe(level, j.getUUID()).isEmpty(), "o vulto saiu da terra antes das 13.000");
			sair(ajudante, j);
			relogio(level, relogioAntes);
			ajudante.succeed();
		});
	}

	/**
	 * A-10 (a AA-1a, 22/11/2026): a caçada de ensino com o jogador PARADO e ferido (5 de vida) bate de 2 a 3 vezes e vai embora: no último
	 * golpe ela se enterra, o golpe a mais não sai, e nenhum golpe tira o último ponto de vida (a trava). Antes, o "2 a 3" era só o teto do
	 * dano: no mundo, ela bateu 8 vezes em 9 s e o matou.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v5_ensino_parado", timeoutTicks = 300)
	public void oEnsinoComOJogadorParadoBateDe2A3EVaiEmbora(GameTestHelper a) {
		GameTestsV4.limpar(a);
		GameTestsV4Abrigo.arena(a);
		ServerPlayer j = GameTestsV4Abrigo.jogador(a, 4.5, 0, 5.5);
		j.setHealth(5.0F);
		CriaturaDoVirus c = GameTestsV4Abrigo.criatura(a, 4, 0, 7, GameTestsV4.sementeQueAtaca(0x5A50L, 0, false), 1);
		ContextoDaNoite.Contexto x = TesteDoDiretor.comoEnsino(c, 3.0F, 3);
		c.setNoAi(true);
		GameTestsV4Abrigo.aoFim(a, 300, c, j);
		float[] vida = { j.getHealth() };
		int[] feridas = { 0 };
		boolean[] ligada = { false };
		a.runAfterDelay(61, () -> {
			c.setNoAi(false);
			GameTestsV4Abrigo.cacar(c, j);
			ligada[0] = true;
		});
		a.onEachTick(() -> {
			if (ligada[0] && j.getHealth() < vida[0]) {
				feridas[0]++;
			}
			vida[0] = j.getHealth();
		});
		a.runAfterDelay(61 + 220, () -> {
			a.assertTrue(x.golpesDados >= 2, "ela não chegou a bater: " + x.golpesDados + " golpes (a fase " + c.fase() + ")");
			a.assertTrue(x.golpesDados <= 3 && feridas[0] <= 3, "ela bateu demais: " + x.golpesDados + " golpes, " + feridas[0] + " feridas");
			a.assertTrue(!j.isDeadOrDying() && j.getHealth() >= 1.0F, "o golpe do ensino tirou o último ponto: a vida " + j.getHealth());
			a.assertTrue(c.isRemoved() || c.fase() == Fase.ENTERRANDO, "ela não foi embora depois do último golpe: a fase " + c.fase());
			GameTestsV4Abrigo.tirar(a, c, j);
			a.succeed();
		});
	}

	/**
	 * A 7ª onda (22/11/2026): o golpe do ensino não empurra. A trava deixa 1,0 de vida, e o empurrão de 0,4 do jogo (o knockback de todo dano
	 * com entidade) jogava o jogador da beira de uma queda, e a queda o matava. O golpe da caçadora comum empurra como no jogo (o controle).
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v5_ensino_empurra", timeoutTicks = 120)
	public void oGolpeDoEnsinoNaoEmpurra(GameTestHelper a) {
		GameTestsV4.limpar(a);
		GameTestsV4Abrigo.arena(a);
		ServerPlayer j = GameTestsV4Abrigo.jogador(a, 4.5, 0, 5.5);
		ServerPlayer outro = GameTestsV4Abrigo.jogador(a, 10.5, 0, 5.5);
		CriaturaDoVirus c = GameTestsV4Abrigo.criatura(a, 4, 0, 7, GameTestsV4.sementeQueAtaca(0x5A50L, 0, false), 1);
		CriaturaDoVirus comum = GameTestsV4Abrigo.criatura(a, 10, 0, 7, GameTestsV4.sementeQueAtaca(0x5A60L, 0, false), 3);
		c.setNoAi(true);
		comum.setNoAi(true);
		TesteDoDiretor.comoEnsino(c, 3.0F, 3);
		GameTestsV4Abrigo.aoFim(a, 120, c, comum, j, outro);
		// o jogador recém-posto não se fere nos primeiros 60 tiques (o spawnInvulnerableTime)
		a.runAfterDelay(70, () -> {
			Vec3 antes = j.getDeltaMovement();
			float vida = j.getHealth();
			c.doHurtTarget(j);
			a.assertTrue(j.getHealth() < vida, "o golpe do ensino não saiu: a vida " + j.getHealth());
			a.assertTrue(j.getDeltaMovement().equals(antes), "o golpe do ensino empurrou: " + j.getDeltaMovement() + " (antes " + antes + ")");
			Vec3 antesDoOutro = outro.getDeltaMovement();
			comum.doHurtTarget(outro);
			a.assertTrue(!outro.getDeltaMovement().equals(antesDoOutro), "o golpe da caçadora comum não empurrou (o controle)");
			GameTestsV4Abrigo.tirar(a, c, comum, j, outro);
			a.succeed();
		});
	}

	/**
	 * A-11a (a 7ª onda; refeito na 8ª, 22/11/2026): quem olha para perto (uma parede a 2 blocos) não vê lugar nenhum da encenação; o lugar
	 * atrás dele, na linha livre, fica GUARDADO, a busca do vulto espera (até 30 s), e quando ele vira para o lugar guardado (lido ANTES da
	 * virada) o vulto sai EXATAMENTE ali, conferido 3 tiques depois (ainda saindo da terra: não cai por tempo). Os chunks vão até 72 blocos
	 * na direção dele, para o céu atrás do lugar ser lido (a nota 3, que nenhum outro lugar desta cena passa).
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v5_encenacao_guardada", timeoutTicks = 300)
	public void oVultoGuardadoDisparaQuandoEleVira(GameTestHelper ajudante) {
		ServerLevel level = ajudante.getLevel();
		long relogioAntes = level.getDayTime();
		relogio(level, diaNovo(level) + 18_000L);
		BlockPos base = ajudante.absolutePos(new BlockPos(1, 1, 1));
		// o lugar a 30 blocos atrás dele, para longe do ponto de nascer do mundo (a encenação nunca a < 24 dele)
		Vec3 fora = Vec3.atCenterOf(base).subtract(Vec3.atCenterOf(level.getSharedSpawnPos())).multiply(1.0, 0.0, 1.0);
		Vec3 dir = fora.lengthSqr() < 1.0 ? new Vec3(1.0, 0.0, 0.0) : fora.normalize();
		BlockPos pes = BlockPos.containing(base.getX() + 0.5 + dir.x * 30.0, base.getY(), base.getZ() + 0.5 + dir.z * 30.0);
		BlockPos alem = BlockPos.containing(base.getX() + 0.5 + dir.x * 72.0, base.getY(), base.getZ() + 0.5 + dir.z * 72.0);
		int cx0 = Math.min(base.getX(), alem.getX()) - 8 >> 4;
		int cx1 = Math.max(base.getX(), alem.getX()) + 8 >> 4;
		int cz0 = Math.min(base.getZ(), alem.getZ()) - 8 >> 4;
		int cz1 = Math.max(base.getZ(), alem.getZ()) + 8 >> 4;
		for (int cx = cx0; cx <= cx1; cx++) {
			for (int cz = cz0; cz <= cz1; cz++) {
				level.setChunkForced(cx, cz, true);
			}
		}
		// o corredor livre do jogador até o lugar, o chão embaixo; e a parede a 2 blocos do outro lado, para onde ele olha
		for (int i = 0; i <= 34; i++) {
			int x = Mth.floor(base.getX() + 0.5 + dir.x * i);
			int z = Mth.floor(base.getZ() + 0.5 + dir.z * i);
			for (int dx = -4; dx <= 4; dx++) {
				for (int dz = -4; dz <= 4; dz++) {
					level.setBlockAndUpdate(new BlockPos(x + dx, base.getY() - 1, z + dz), Blocks.STONE.defaultBlockState());
					for (int dy = 0; dy <= 3; dy++) {
						level.setBlockAndUpdate(new BlockPos(x + dx, base.getY() + dy, z + dz), Blocks.AIR.defaultBlockState());
					}
				}
			}
		}
		for (int w = -5; w <= 5; w++) {
			for (int dy = -1; dy <= 5; dy++) {
				level.setBlockAndUpdate(BlockPos.containing(base.getX() + 0.5 - dir.x * 2.0 - dir.z * w, base.getY() + dy,
						base.getZ() + 0.5 - dir.z * 2.0 + dir.x * w), Blocks.STONE.defaultBlockState());
			}
		}
		ServerPlayer j = jogador(ajudante, new BlockPos(1, 1, 1));
		float paraOLugar = (float) (Mth.atan2(dir.z, dir.x) * Mth.RAD_TO_DEG) - 90.0F;
		virar(j, paraOLugar + 180.0F);
		TesteDoDiretor.abrirNoite(level, j);
		ajudante.onEachTick(() -> TesteDoDiretor.tique(level));
		ajudante.runAfterDelay(10, () -> {
			ajudante.assertTrue(TesteDoDiretor.lugarDaEncenacao(level, j, pes) == null, "o lugar atrás dele está à vista (o controle do teste)");
			ajudante.assertTrue(TesteDoDiretor.lugarGuardado(level, j, pes) != null, "o lugar atrás dele, na linha livre, não serve para guardar");
			ajudante.assertTrue(TesteDoDiretor.vultoGuardado(level, j, pes), "o vulto não guardou o lugar");
		});
		// 10 s olhando a parede: nada sai (sempre à vista), e a busca segue; o lugar guardado é lido ANTES da virada, e ele vira para lá
		BlockPos[] guardado = { null };
		boolean[] antes = { false, false };
		ajudante.runAfterDelay(210, () -> {
			antes[0] = TesteDoDiretor.criaturasDe(level, j.getUUID()).isEmpty();
			antes[1] = TesteDoDiretor.buscas(level, j.getUUID(), "VULTO") == 1;
			guardado[0] = TesteDoDiretor.guardadoDoVulto(level, j.getUUID());
			if (guardado[0] != null) {
				Vec3 d = Vec3.atBottomCenterOf(guardado[0]).subtract(j.position());
				virar(j, (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90.0F);
			}
		});
		// 3 tiques depois da virada: o vulto ainda sai da terra (49 tiques), no lugar guardado
		ajudante.runAfterDelay(213, () -> {
			List<CriaturaDoVirus> l = TesteDoDiretor.criaturasDe(level, j.getUUID());
			boolean noGuardado = guardado[0] != null && l.size() == 1 && l.get(0).blockPosition().distManhattan(guardado[0]) <= 1;
			String onde = l.isEmpty() ? "nenhum lugar" : l.get(0).blockPosition().toShortString();
			String qual = guardado[0] == null ? "nenhum" : guardado[0].toShortString();
			// a limpeza antes das conferências: a falha não deixa a noite nem os chunks forçados para os lotes seguintes
			l.forEach(CriaturaDoVirus::discard);
			for (int cx = cx0; cx <= cx1; cx++) {
				for (int cz = cz0; cz <= cz1; cz++) {
					level.setChunkForced(cx, cz, false);
				}
			}
			sair(ajudante, j);
			relogio(level, relogioAntes);
			ajudante.assertTrue(antes[0], "o vulto saiu sem estar à vista");
			ajudante.assertTrue(antes[1], "a busca do vulto desistiu antes de ele virar");
			ajudante.assertTrue(guardado[0] != null, "a busca do vulto não tinha lugar guardado na hora da virada");
			ajudante.assertTrue(noGuardado, "o vulto não saiu no lugar guardado " + qual + ": " + l.size() + " criaturas, em " + onde);
			ajudante.succeed();
		});
	}

	/**
	 * A 8ª onda (22/11/2026): o golpe do ensino na janela de invulnerabilidade aberta por OUTRA fonte (a queda, o fogo: aqui 1,0 de dano
	 * comum) sai com 0: não fere e não conta. Antes, o jogo feria o que passava do dano da janela (3 - 1 = 2) e o golpe não contava.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v5_ensino_janela", timeoutTicks = 120)
	public void oGolpeNaJanelaDeOutraFonteNaoFere(GameTestHelper a) {
		GameTestsV4.limpar(a);
		GameTestsV4Abrigo.arena(a);
		ServerPlayer j = GameTestsV4Abrigo.jogador(a, 4.5, 0, 5.5);
		CriaturaDoVirus c = GameTestsV4Abrigo.criatura(a, 4, 0, 7, GameTestsV4.sementeQueAtaca(0x5A50L, 0, false), 1);
		c.setNoAi(true);
		ContextoDaNoite.Contexto x = TesteDoDiretor.comoEnsino(c, 3.0F, 2);
		GameTestsV4Abrigo.aoFim(a, 120, c, j);
		// o jogador recém-posto não se fere nos primeiros 60 tiques (o spawnInvulnerableTime)
		a.runAfterDelay(70, () -> {
			float vida = j.getHealth();
			j.hurt(a.getLevel().damageSources().generic(), 1.0F);
			c.doHurtTarget(j);
			float depois = j.getHealth();
			int golpes = x.golpesDados;
			GameTestsV4Abrigo.tirar(a, c, j);
			a.assertTrue(Math.abs(vida - 1.0F - depois) < 0.01F, "o golpe do ensino na janela de outra fonte feriu: " + vida + " -> " + depois);
			a.assertTrue(golpes == 0, "o golpe do ensino na janela de outra fonte contou: " + golpes + " golpes");
			a.succeed();
		});
	}

	/**
	 * A-11d (a AA-1b, 22/11/2026): a vala funda (8 blocos) entre o jogador parado e a metade do anel de 24 a 32 blocos, no escuro. O lugar
	 * do ensino é o do diretor (a linha do chão): do outro lado da vala ou no fundo dela, nunca; do lado dele, sim. O controle no mesmo chão:
	 * o sorteio de antes aceitava o outro lado, de onde a da AA-1b caiu na ravina e ficou no fundo. Depois ela nasce do lado dele, perdida
	 * (na PROCURA, com a pista no lugar dela), e faz contato: a pista exata a cada segundo, até o contato. Os chunks do anel ficam forçados
	 * (o diretor só lê em chunk que tica) e o chão posto sai no fim.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v5_ensino_vala", timeoutTicks = 700)
	public void oEnsinoNasceDoLadoDeleDaValaEFazContato(GameTestHelper a) {
		GameTestsV4.limpar(a);
		// a noite (o relógio de antes volta no tirar)
		GameTestsV4Abrigo.arena(a, 0, 0, 0, 0);
		ServerLevel level = a.getLevel();
		vala(a, true);
		ServerPlayer j = GameTestsV4Abrigo.jogador(a, 0.5, VALA_CHAO + 1, 0.5);
		// olhando para o leste: o oeste do anel, dos dois lados da vala, fica fora da tela dele
		virar(j, -90.0F);
		TesteDoDiretor.abrirNoite(level, j);
		// tudo agendado aqui, antes do 1º tique (o 27º, 22/11/2026): o GameTestInfo roda os agendados por um iterador do mapa deles, e os ~700
		// do onEachTick agendados DENTRO de um agendado refaziam a tabela no meio da volta; o agendado ficava e rodava de novo no tique
		// seguinte: duas criaturas, a pista só para a 2ª (o contato em 7 s), e a 1ª, sem pista, parada a ~20 blocos
		CriaturaDoVirus[] c = { null };
		String[] contas = { "" };
		double[] menor = { Double.MAX_VALUE };
		boolean[] perdida = { false };
		a.onEachTick(() -> {
			TesteDoDiretor.tique(level);
			if (perdida[0] && c[0] != null && !c[0].isRemoved()) {
				menor[0] = Math.min(menor[0], c[0].distanceTo(j));
			}
		});
		// 1 s para os chunks forçados ticarem; então os sorteios e o nascer
		a.runAfterDelay(20, () -> {
			BlockPos o = a.absolutePos(BlockPos.ZERO);
			int[] antes = new int[3];
			int[] agora = new int[3];
			BlockPos lugar = null;
			for (int i = 0; i < 400; i++) {
				BlockPos sem = TesteDoDiretor.lugarDoEnsino(level, j, false);
				if (sem != null) {
					antes[ladoDaVala(sem, o)]++;
				}
				BlockPos com = TesteDoDiretor.lugarDoEnsino(level, j, true);
				if (com != null) {
					agora[ladoDaVala(com, o)]++;
					lugar = lugar == null && ladoDaVala(com, o) == 0 ? com : lugar;
				}
			}
			contas[0] = String.format(Locale.ROOT, "o sorteio de antes: %d do lado dele, %d do outro lado, %d no fundo; o do diretor: %d, %d, %d",
					antes[0], antes[1], antes[2], agora[0], agora[1], agora[2]);
			GameTestsV4Abrigo.medida("A-11d, a vala: " + contas[0]);
			c[0] = antes[1] == 0 || agora[1] > 0 || agora[2] > 0 || lugar == null ? null : TesteDoDiretor.porEnsino(level, j, lugar);
			if (c[0] == null) {
				vala(a, false);
				GameTestsV4Abrigo.tirar(a, j);
				a.fail(antes[1] == 0 ? "o controle não pôs nenhum lugar do outro lado da vala: " + contas[0]
						: lugar == null ? "nenhum lugar do lado dele: " + contas[0]
						: agora[1] > 0 || agora[2] > 0 ? "o ensino nasceria do outro lado da vala ou no fundo dela: " + contas[0]
						: "a de ensino não coube em " + lugar.toShortString());
			}
		});
		a.runAfterDelay(20 + 60, () -> {
			// saída da terra (49 tiques), perdida: na PROCURA, com a pista no lugar dela, longe dele e no escuro
			c[0].ordenar(Ordem.PROCURAR);
			c[0].darPista(c[0].blockPosition());
			perdida[0] = true;
		});
		a.runAfterDelay(20 + 60 + 500, () -> {
			double d = menor[0];
			vala(a, false);
			GameTestsV4Abrigo.tirar(a, c[0], j);
			a.assertTrue(d < ParametrosDaNoite.CHEGOU, "a de ensino do lado dele não fez contato: no mínimo a " + d + " blocos; " + contas[0]);
			a.succeed();
		});
		// o fim do tempo (o teste que falhou): o chão e os chunks aos 697, a criatura, o jogador e o relógio aos 698
		a.runAfterDelay(697, () -> vala(a, false));
		a.runAfterDelay(698, () -> GameTestsV4Abrigo.tirar(a, c[0], j));
	}

	/** O chão do A-11d (o topo em y 7, os pés em 8): de -33 a 33 em x e z, menos a vala de z 5 a 11 (até o chão do mundo, 8 abaixo). */
	private static final int VALA_CHAO = 7;

	/** Os chunks que a {@link #vala} forçou (só eles saem no fim: os que já estavam forçados ficam). */
	private static final List<int[]> FORCADOS_PELA_VALA = new java.util.ArrayList<>();

	/**
	 * Põe (ou tira, com {@code por} falso) o chão em volta da vala, com a vala e o ar de cima limpos; e força os chunks do anel e da linha
	 * (até 41 blocos do meio) que ainda não estavam forçados, ou os solta.
	 */
	private static void vala(GameTestHelper a, boolean por) {
		ServerLevel level = a.getLevel();
		BlockPos o = a.absolutePos(BlockPos.ZERO);
		if (por) {
			forcarChunks(a, true, 41);
		}
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		for (int x = -33; x <= 33; x++) {
			for (int z = -33; z <= 33; z++) {
				boolean naVala = z >= 5 && z <= 11;
				for (int y = naVala ? 0 : VALA_CHAO; y <= VALA_CHAO + 3; y++) {
					BlockState s = por && y == VALA_CHAO && !naVala ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState();
					p.set(o.getX() + x, o.getY() + y, o.getZ() + z);
					if (!level.getBlockState(p).equals(s)) {
						level.setBlock(p, s, 2);
					}
				}
			}
		}
		if (!por) {
			forcarChunks(a, false, 0);
		}
	}

	/** Força os chunks até {@code raio} blocos do meio que ainda não estavam forçados ({@code por}) ou solta os que forçou. */
	private static void forcarChunks(GameTestHelper a, boolean por, int raio) {
		ServerLevel level = a.getLevel();
		BlockPos o = a.absolutePos(BlockPos.ZERO);
		if (por) {
			for (int cx = o.getX() - raio >> 4; cx <= o.getX() + raio >> 4; cx++) {
				for (int cz = o.getZ() - raio >> 4; cz <= o.getZ() + raio >> 4; cz++) {
					if (!level.getForcedChunks().contains(net.minecraft.world.level.ChunkPos.asLong(cx, cz))) {
						level.setChunkForced(cx, cz, true);
						FORCADOS_PELA_VALA.add(new int[] { cx, cz });
					}
				}
			}
			return;
		}
		for (int[] k : FORCADOS_PELA_VALA) {
			level.setChunkForced(k[0], k[1], false);
		}
		FORCADOS_PELA_VALA.clear();
	}

	/** O que vai em cada lugar relativo da {@link #montar}: a pedra ou o ar. */
	private interface Montagem {
		boolean pedra(int x, int y, int z);
	}

	/**
	 * Põe (ou tira, com {@code por} falso: o ar) a pedra que {@code m} diz de -{@code raio} a {@code raio} em x e z e de 0 a 10 em y (o
	 * resto, o ar), com os chunks forçados até o fim (8 blocos além).
	 */
	private static void montar(GameTestHelper a, boolean por, int raio, Montagem m) {
		ServerLevel level = a.getLevel();
		BlockPos o = a.absolutePos(BlockPos.ZERO);
		if (por) {
			forcarChunks(a, true, raio + 8);
		}
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		for (int x = -raio; x <= raio; x++) {
			for (int z = -raio; z <= raio; z++) {
				for (int y = 0; y <= 10; y++) {
					BlockState s = por && m.pedra(x, y, z) ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState();
					p.set(o.getX() + x, o.getY() + y, o.getZ() + z);
					if (!level.getBlockState(p).equals(s)) {
						level.setBlock(p, s, 2);
					}
				}
			}
		}
		if (!por) {
			forcarChunks(a, false, 0);
		}
	}

	/** O prédio de 2 andares do A-11d (a 10ª onda): 7 x 7, as paredes de y 0 a 7, a laje em y 3, o telhado em y 7, a porta a oeste. */
	private static final Montagem PREDIO = (x, y, z) -> Math.abs(x) <= 3 && Math.abs(z) <= 3 && y <= 7 && (Math.abs(x) == 3 || Math.abs(z) == 3
			? !(x == -3 && z == 0 && y <= 1) : y == 3 || y == 7);

	/**
	 * O poço do A-11d (a 10ª onda): o chão de cima em y 7 (os pés em 8) de -66 a 66 (toda a faixa da busca, até 64: o chão do mundo, 8
	 * abaixo, fica só embaixo dele) e o poço de 1 x 1 até o chão do mundo, com as paredes de pedra em volta.
	 */
	private static final Montagem POCO = (x, y, z) -> !(x == 0 && z == 0) && (y == 7 || Math.abs(x) <= 1 && Math.abs(z) <= 1 && y < 7);

	/** 0: do lado dele (o chão de cima, z < 5); 1: do outro lado da vala (o chão de cima, z > 11); 2: embaixo (o fundo da vala). */
	private static int ladoDaVala(BlockPos lugar, BlockPos o) {
		return lugar.getY() - o.getY() < VALA_CHAO + 1 ? 2 : lugar.getZ() - o.getZ() > 11 ? 1 : 0;
	}

	/**
	 * A 10ª onda (22/11/2026, o achado 1 da revisão independente): o jogador PARADO no térreo de um prédio de 2 andares, no escuro. A pista
	 * exata do ensino são os pés dele (antes, o chão de cima da coluna: o telhado, a 8 acima, e ela ia para lá); o ensino nasce na rua, de
	 * 24 a 32 (a linha do chão atravessa o prédio pelo térreo), entra pela porta, faz contato e bate.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v5_ensino_predio", timeoutTicks = 900)
	public void oEnsinoAchaOJogadorNoTerreoDoPredio(GameTestHelper a) {
		GameTestsV4.limpar(a);
		// a noite (o relógio de antes volta no tirar)
		GameTestsV4Abrigo.arena(a, 0, 0, 0, 0);
		ServerLevel level = a.getLevel();
		montar(a, true, 33, PREDIO);
		ServerPlayer j = GameTestsV4Abrigo.jogador(a, 0.5, 0, 0.5);
		virar(j, -90.0F);
		TesteDoDiretor.abrirNoite(level, j);
		// tudo agendado antes do 1º tique (a lição do 27º)
		CriaturaDoVirus[] c = { null };
		BlockPos[] pista = { null };
		int[] golpes = { 0 };
		a.onEachTick(() -> {
			TesteDoDiretor.tique(level);
			ContextoDaNoite.Contexto x = c[0] == null ? null : ContextoDaNoite.de(c[0]);
			if (x != null) {
				pista[0] = pista[0] == null ? x.pista : pista[0];
				golpes[0] = Math.max(golpes[0], x.golpesDados);
			}
		});
		a.runAfterDelay(20, () -> {
			BlockPos o = a.absolutePos(BlockPos.ZERO);
			BlockPos lugar = null;
			for (int i = 0; i < 400 && lugar == null; i++) {
				lugar = TesteDoDiretor.lugarDoEnsino(level, j, true);
			}
			boolean naRua = lugar != null && lugar.getY() == o.getY() && (Math.abs(lugar.getX() - o.getX()) > 3 || Math.abs(lugar.getZ() - o.getZ()) > 3);
			c[0] = naRua ? TesteDoDiretor.porEnsino(level, j, lugar) : null;
			if (c[0] == null) {
				montar(a, false, 33, PREDIO);
				GameTestsV4Abrigo.tirar(a, j);
				a.fail(lugar == null ? "nenhum lugar do ensino para o jogador no térreo do prédio" : "o ensino nasceria fora da rua: " + lugar.toShortString());
			}
		});
		a.runAfterDelay(20 + 800, () -> {
			float vida = j.getHealth();
			BlockPos pes = j.blockPosition();
			montar(a, false, 33, PREDIO);
			GameTestsV4Abrigo.tirar(a, c[0], j);
			a.assertTrue(pista[0] != null && pista[0].equals(pes), "a pista do ensino não são os pés dele (" + pes.toShortString() + "): " + pista[0]);
			a.assertTrue(golpes[0] >= 1 && vida < 20.0F, "o ensino não bateu no jogador do térreo: " + golpes[0] + " golpes, a vida " + vida);
			a.succeed();
		});
		// o fim do tempo (o teste que falhou): o prédio e os chunks aos 897, a criatura, o jogador e o relógio aos 898
		a.runAfterDelay(897, () -> montar(a, false, 33, PREDIO));
		a.runAfterDelay(898, () -> GameTestsV4Abrigo.tirar(a, c[0], j));
	}

	/**
	 * A 10ª onda (22/11/2026, o achado 2): o jogador no fundo de um poço aberto de 8, no escuro. A linha do chão recusa todo lugar (a queda
	 * para dentro do poço) e a 1ª busca do ensino vence sem lugar; a seguinte vai sem a linha (a volta: a linha é preferência, não
	 * exigência), e o ensino nasce. Antes, toda busca vencia, o ensino nunca nascia e a principal ficava esperando o nascer.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v5_ensino_poco", timeoutTicks = 500)
	public void oEnsinoNasceParaQuemEstaNoFundoDoPoco(GameTestHelper a) {
		GameTestsV4.limpar(a);
		GameTestsV4Abrigo.arena(a, 0, 0, 0, 0);
		ServerLevel level = a.getLevel();
		montar(a, true, 66, POCO);
		ServerPlayer j = GameTestsV4Abrigo.jogador(a, 0.5, 0, 0.5);
		TesteDoDiretor.abrirNoite(level, j);
		boolean[] antes = { false };
		a.onEachTick(() -> TesteDoDiretor.tique(level));
		// a 1ª busca (a da mente: o pedido de nascer); a 2ª no fim da 1ª (14,5 dos 15 s), com ela ainda de pé (o nascer de novo da mente)
		a.runAfterDelay(20, () -> TesteDoDiretor.buscarEnsino(level, j));
		a.runAfterDelay(20 + 290, () -> {
			antes[0] = TesteDoDiretor.criaturasDe(level, j.getUUID()).isEmpty();
			TesteDoDiretor.buscarEnsino(level, j);
		});
		a.runAfterDelay(20 + 290 + 100, () -> {
			List<CriaturaDoVirus> l = TesteDoDiretor.criaturasDe(level, j.getUUID());
			int n = l.size();
			l.forEach(CriaturaDoVirus::discard);
			montar(a, false, 66, POCO);
			GameTestsV4Abrigo.tirar(a, j);
			a.assertTrue(antes[0], "o ensino nasceu na 1ª busca, com a linha do chão, para quem está no fundo do poço");
			a.assertTrue(n >= 1, "o ensino não nasceu na busca de depois da volta: " + n + " criaturas");
			a.succeed();
		});
		a.runAfterDelay(497, () -> {
			TesteDoDiretor.criaturasDe(level, j.getUUID()).forEach(CriaturaDoVirus::discard);
			montar(a, false, 66, POCO);
		});
		a.runAfterDelay(498, () -> GameTestsV4Abrigo.tirar(a, j));
	}

	/** Vira o jogador de teste (o corpo e a cabeça) para o rumo {@code yaw}, olhando reto. */
	private static void virar(ServerPlayer j, float yaw) {
		j.setYRot(yaw);
		j.setYHeadRot(yaw);
		j.yHeadRotO = yaw;
		j.setXRot(0.0F);
	}
}
