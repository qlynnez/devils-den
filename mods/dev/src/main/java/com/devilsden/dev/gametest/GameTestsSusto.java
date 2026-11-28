package com.devilsden.dev.gametest;

import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.entidade.EventosDaCriatura;
import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.goals.abrigo.Fogueiras;
import com.devilsden.criaturas.goals.caca.RedeDoSusto;
import com.devilsden.criaturas.navegacao.CustosDoCaminho;
import com.devilsden.criaturas.noite.ContextoDaNoite;
import com.devilsden.criaturas.noite.DanoDaCriatura;
import com.devilsden.criaturas.noite.DiretorDaNoite;
import com.devilsden.criaturas.noite.ModoDeMedida;
import com.devilsden.criaturas.noite.RegraDoSusto;
import com.devilsden.criaturas.noite.TesteDoDiretor;
import com.devilsden.criaturas.percepcao.Percepcao;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.BeforeBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * OS GAMETESTS DO SUSTO QUE MATA NO ESCURO (a J3 da jogabilidade, 26/11/2026; a família Dev-gt-susto; o pedido da J3, a seção 5 "As provas").
 * O pedido do dono: no escuro, sem luz nenhuma, a criatura que caça chega perto e, em vez de atacar, dá o susto, e ele morre; desde a 1ª noite.
 * <p>
 * <b>A regra de jogo:</b> no servidor do GameTest, a {@code sustoNoEscuro} nasce DESLIGADA ({@code RegraDoSusto}: os GameTests de antes
 * seguem medindo a caçada de sempre no mundo plano à meia-noite, que é o escuro do susto). Cada lote daqui a LIGA no {@code @BeforeBatch} e a
 * DESLIGA no {@code @AfterBatch} (que o jogo roda também quando o teste falha ou estoura o tempo); o lote {@code j3_sem_regra} a deixa
 * desligada. CADA TESTE NUM LOTE SÓ DELE (a regra das criaturas ao ar livre: a do lote ao lado caçaria o jogador deste) e de noite (a arena
 * da V4-p2: o chão, a meia-noite).
 * <p>
 * <b>O escuro do teste:</b> a céu aberto à meia-noite, sem tocha, a luz de BLOCO nos olhos é 0 (o céu da noite não conta). O jogador de teste
 * não tica (a conexão é falsa): fica onde é posto, e a invulnerabilidade do nascer acaba nos 60 tiques; a criatura fica parada até lá
 * ({@link #LIGA}).
 * <p>
 * A morte de verdade no mundo plano não chama a graça (o {@code MorteNaNoite} só roda no mundo Devils Den): o teste a chama com a fonte da
 * morte ({@code TesteDoDiretor.morreu}), como o jogo chamaria. O modo de medida chama a graça sozinho.
 */
public class GameTestsSusto implements FabricGameTest {
	/** O jogador de teste sai da invulnerabilidade do nascer (60 tiques): a criatura começa depois. */
	static final int LIGA = 61;

	// ---------------------------------------------------------------- a regra em cada lote

	static void ligar(ServerLevel level) {
		RegraDoSusto.definir(level, true);
	}

	static void desligar(ServerLevel level) {
		RegraDoSusto.definir(level, false);
		ModoDeMedida.ligar(false);
	}

	@BeforeBatch(batch = "j3_n2")
	public void antesN2(ServerLevel l) {
		ligar(l);
	}

	@AfterBatch(batch = "j3_n2")
	public void depoisN2(ServerLevel l) {
		desligar(l);
	}

	@BeforeBatch(batch = "j3_n1_ensino")
	public void antesEnsino(ServerLevel l) {
		ligar(l);
	}

	@AfterBatch(batch = "j3_n1_ensino")
	public void depoisEnsino(ServerLevel l) {
		desligar(l);
	}

	@BeforeBatch(batch = "j3_n1_tocha")
	public void antesEnsinoTocha(ServerLevel l) {
		ligar(l);
	}

	@AfterBatch(batch = "j3_n1_tocha")
	public void depoisEnsinoTocha(ServerLevel l) {
		desligar(l);
	}

	@BeforeBatch(batch = "j3_tocha_mao")
	public void antesTochaMao(ServerLevel l) {
		ligar(l);
	}

	@AfterBatch(batch = "j3_tocha_mao")
	public void depoisTochaMao(ServerLevel l) {
		desligar(l);
	}

	@BeforeBatch(batch = "j3_tocha_outra")
	public void antesTochaOutra(ServerLevel l) {
		ligar(l);
	}

	@AfterBatch(batch = "j3_tocha_outra")
	public void depoisTochaOutra(ServerLevel l) {
		desligar(l);
	}

	@BeforeBatch(batch = "j3_luz_4")
	public void antesLuz4(ServerLevel l) {
		ligar(l);
	}

	@AfterBatch(batch = "j3_luz_4")
	public void depoisLuz4(ServerLevel l) {
		desligar(l);
	}

	@BeforeBatch(batch = "j3_fogueira")
	public void antesFogueira(ServerLevel l) {
		ligar(l);
	}

	@AfterBatch(batch = "j3_fogueira")
	public void depoisFogueira(ServerLevel l) {
		desligar(l);
	}

	@BeforeBatch(batch = "j3_vidro")
	public void antesVidro(ServerLevel l) {
		ligar(l);
	}

	@AfterBatch(batch = "j3_vidro")
	public void depoisVidro(ServerLevel l) {
		desligar(l);
	}

	@BeforeBatch(batch = "j3_parede")
	public void antesParede(ServerLevel l) {
		ligar(l);
	}

	@AfterBatch(batch = "j3_parede")
	public void depoisParede(ServerLevel l) {
		desligar(l);
	}

	@BeforeBatch(batch = "j3_armadura")
	public void antesArmadura(ServerLevel l) {
		ligar(l);
	}

	@AfterBatch(batch = "j3_armadura")
	public void depoisArmadura(ServerLevel l) {
		desligar(l);
	}

	@BeforeBatch(batch = "j3_fogo")
	public void antesFogo(ServerLevel l) {
		ligar(l);
	}

	@AfterBatch(batch = "j3_fogo")
	public void depoisFogo(ServerLevel l) {
		desligar(l);
	}

	@BeforeBatch(batch = "j3_medida")
	public void antesMedida(ServerLevel l) {
		ligar(l);
	}

	@AfterBatch(batch = "j3_medida")
	public void depoisMedida(ServerLevel l) {
		desligar(l);
	}

	@BeforeBatch(batch = "j3_dois")
	public void antesDois(ServerLevel l) {
		ligar(l);
	}

	@AfterBatch(batch = "j3_dois")
	public void depoisDois(ServerLevel l) {
		desligar(l);
	}

	@BeforeBatch(batch = "j3_bote_falha")
	public void antesBoteFalha(ServerLevel l) {
		ligar(l);
	}

	@AfterBatch(batch = "j3_bote_falha")
	public void depoisBoteFalha(ServerLevel l) {
		desligar(l);
	}

	@BeforeBatch(batch = "j3_chegando")
	public void antesChegando(ServerLevel l) {
		ligar(l);
	}

	@AfterBatch(batch = "j3_chegando")
	public void depoisChegando(ServerLevel l) {
		desligar(l);
	}

	@BeforeBatch(batch = "j3_fogueira_reta")
	public void antesFogueiraReta(ServerLevel l) {
		ligar(l);
	}

	@AfterBatch(batch = "j3_fogueira_reta")
	public void depoisFogueiraReta(ServerLevel l) {
		desligar(l);
	}

	@BeforeBatch(batch = "j3_sem_regra")
	public void antesSemRegra(ServerLevel l) {
		desligar(l);
	}

	@AfterBatch(batch = "j3_sem_regra")
	public void depoisSemRegra(ServerLevel l) {
		desligar(l);
	}

	// ---------------------------------------------------------------- os ajudantes

	/** A arena da V4-p2 à meia-noite, o jogador no escuro em (4,5; 0; 5,5) olhando para +z e a criatura parada no ponto relativo. */
	static ServerPlayer jogador(GameTestHelper a) {
		GameTestsV4.limpar(a);
		GameTestsV4Abrigo.arena(a);
		return GameTestsV4Abrigo.jogador(a, 4.5, 0, 5.5);
	}

	/** A criatura (a semente que ataca, sem a que espreita nem a paciente, sem escalar) com a noite N do diretor (a caçadora), parada. */
	static CriaturaDoVirus criatura(GameTestHelper a, int x, int z, long base, int noite) {
		CriaturaDoVirus c = GameTestsV4Abrigo.criatura(a, x, 0, z, GameTestsV4.sementeQueAtaca(base, 0, false), noite);
		ContextoDaNoite.definirNoite(c, noite, false);
		c.setNoAi(true);
		return c;
	}

	/** Liga a criatura na caça do jogador. */
	static void cacar(CriaturaDoVirus c, ServerPlayer j) {
		c.setNoAi(false);
		GameTestsV4Abrigo.cacar(c, j);
	}

	/** O susto saiu (o evento 108 no servidor)? */
	static boolean assustou(CriaturaDoVirus c) {
		return c.emitidoEm(EventosDaCriatura.SUSTO) >= 0L;
	}

	/** Os recados do susto ao jogador: o aviso, a cena e o fim. */
	static String recados(ServerPlayer j) {
		UUID u = j.getUUID();
		return String.format(Locale.ROOT, "aviso %d, cena %d, fim %d", RedeDoSusto.envios(u, RedeDoSusto.AVISO), RedeDoSusto.envios(u, RedeDoSusto.CENA),
				RedeDoSusto.envios(u, RedeDoSusto.FIM));
	}

	/** Nenhum recado do susto ao jogador. */
	static boolean nenhumRecado(ServerPlayer j) {
		UUID u = j.getUUID();
		return RedeDoSusto.envios(u, RedeDoSusto.AVISO) == 0 && RedeDoSusto.envios(u, RedeDoSusto.CENA) == 0 && RedeDoSusto.envios(u, RedeDoSusto.FIM) == 0;
	}

	/** Ele morreu de susto: morto, a última fonte é o tipo do susto, e ela é a fonte. */
	static void morreuDeSusto(GameTestHelper a, ServerPlayer j, CriaturaDoVirus c) {
		a.assertTrue(j.isDeadOrDying(), "ele não morreu: a vida " + j.getHealth() + ", " + recados(j) + ", a fase dela " + c.fase());
		DamageSource f = j.getLastDamageSource();
		a.assertTrue(f != null && f.is(DanoDaCriatura.SUSTO), "a morte não foi pelo susto: " + (f == null ? "nenhuma fonte" : f.getMsgId()));
		a.assertTrue(f.getEntity() == c, "a fonte do susto não é ela");
		a.assertTrue(assustou(c), "o evento 108 não saiu");
		a.assertTrue(RedeDoSusto.envios(j.getUUID(), RedeDoSusto.AVISO) == 1 && RedeDoSusto.envios(j.getUUID(), RedeDoSusto.CENA) == 1,
				"os recados à vítima: " + recados(j));
	}

	/**
	 * O jogador nunca leva o susto em {@code tiques} de caça (o teste falha no tique em que o recado ou o 108 sai). Com o {@code controle}, no
	 * fim, a investida tem de ter chegado ao bote (o susto teve onde abrir e não abriu; sem isso, o teste passaria com ela parada longe).
	 */
	static void nuncaAssusta(GameTestHelper a, ServerPlayer j, CriaturaDoVirus c, int tiques, String onde, boolean controle, Runnable antesDeLigar) {
		AtomicBoolean ligada = new AtomicBoolean(false);
		a.runAfterDelay(LIGA, () -> {
			antesDeLigar.run();
			cacar(c, j);
			ligada.set(true);
		});
		a.onEachTick(() -> {
			if (ligada.get()) {
				a.assertFalse(assustou(c), "o susto saiu " + onde + ": " + recados(j) + ", a luz de bloco nos olhos " + Percepcao.luzDeBlocoNosOlhos(j));
				a.assertTrue(nenhumRecado(j), "um recado do susto saiu " + onde + ": " + recados(j));
				a.assertFalse(j.isDeadOrDying(), "ele morreu " + onde);
			}
		});
		a.runAfterDelay(LIGA + tiques, () -> {
			if (controle) {
				a.assertTrue(c.caca().ultimoBote() >= 0L, "o controle: a investida não chegou ao bote " + onde + " (a fase " + c.fase() + ")");
			}
			GameTestsV4Abrigo.tirar(a, c, j);
			a.succeed();
		});
	}

	/** Veste a peça de diamante com a Proteção IV e aplica os atributos dela (o jogador de teste não tica: o {@code GameTestsV4.vestir}). */
	static void vestir(ServerPlayer j, EquipmentSlot encaixe, Item peca) {
		ItemStack item = new ItemStack(peca);
		item.enchant(Enchantments.ALL_DAMAGE_PROTECTION, 4);
		j.setItemSlot(encaixe, item);
		j.getAttributes().addTransientAttributeModifiers(item.getAttributeModifiers(encaixe));
	}

	// ---------------------------------------------------------------- os testes

	/**
	 * Na N2, no escuro: ela assusta (o aviso, o bote ao rosto, o 108), ele morre com o tipo novo, ela é a fonte, e a morte com essa fonte dá a
	 * graça: ela se enterra, e ele fica na graça até o amanhecer.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "j3_n2", timeoutTicks = 400)
	public void naN2NoEscuroElaAssustaEEleMorre(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		ServerPlayer j = jogador(a);
		CriaturaDoVirus c = criatura(a, 4, 11, 0x6210L, 2);
		GameTestsV4Abrigo.aoFim(a, 400, c, j);
		a.runAfterDelay(LIGA, () -> {
			a.assertTrue(Percepcao.semLuz(j), "o jogador não está no escuro: a luz de bloco " + Percepcao.luzDeBlocoNosOlhos(j));
			cacar(c, j);
		});
		a.startSequence()
				.thenWaitUntil(() -> a.assertTrue(j.isDeadOrDying(), "ainda vivo: " + recados(j) + ", a fase dela " + c.fase()))
				.thenExecute(() -> {
					morreuDeSusto(a, j, c);
					// a graça, pela fonte da morte (o MorteNaNoite do mundo Devils Den, aqui pelo gancho)
					TesteDoDiretor.morreu(level, j, j.getLastDamageSource());
					a.assertTrue(DiretorDaNoite.emGraca(level, j.getUUID()), "o susto não deu a graça");
				})
				.thenWaitUntil(() -> a.assertTrue(c.isRemoved() || c.fase() == Fase.ENTERRANDO || c.fase() == Fase.SUMIDA,
						"ela não se enterrou depois de pegá-lo: " + c.fase()))
				.thenExecute(() -> {
					TesteDoDiretor.esquecer(level, j.getUUID());
					GameTestsV4Abrigo.tirar(a, c, j);
				})
				.thenSucceed();
	}

	/** Na N1, no escuro: o ENSINO assusta e mata (a decisão do dono: "desde a 1ª noite"); nenhum golpe dele foi dado. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "j3_n1_ensino", timeoutTicks = 400)
	public void naN1NoEscuroOEnsinoAssustaEMata(GameTestHelper a) {
		ServerPlayer j = jogador(a);
		CriaturaDoVirus c = criatura(a, 4, 11, 0x6220L, 1);
		ContextoDaNoite.Contexto x = TesteDoDiretor.comoEnsino(c, 3.0F, 3);
		GameTestsV4Abrigo.aoFim(a, 400, c, j);
		a.runAfterDelay(LIGA, () -> cacar(c, j));
		a.startSequence()
				.thenWaitUntil(() -> a.assertTrue(j.isDeadOrDying(), "o ensino não matou no escuro: " + recados(j) + ", a fase dela " + c.fase()))
				.thenExecute(() -> {
					morreuDeSusto(a, j, c);
					a.assertTrue(x.golpesDados == 0, "o ensino deu golpes antes do susto: " + x.golpesDados);
					GameTestsV4Abrigo.tirar(a, c, j);
				})
				.thenSucceed();
	}

	/**
	 * Na N1 com a tocha na mão (ela atrás dele: fora do facho), o ensino não mata: a investida bate de 2 a 3 e vai embora, e a trava da vida
	 * dos golpes segue (o golpe do ensino nunca tira o último ponto).
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "j3_n1_tocha", timeoutTicks = 500)
	public void naN1ComATochaOEnsinoNaoMata(GameTestHelper a) {
		ServerPlayer j = jogador(a);
		j.setHealth(5.0F);
		j.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.TORCH));
		CriaturaDoVirus c = criatura(a, 4, 0, 0x6230L, 1);
		ContextoDaNoite.Contexto x = TesteDoDiretor.comoEnsino(c, 3.0F, 3);
		GameTestsV4Abrigo.aoFim(a, 500, c, j);
		a.runAfterDelay(LIGA, () -> {
			a.assertFalse(Percepcao.semLuz(j), "a tocha na mão não conta como luz");
			cacar(c, j);
		});
		a.onEachTick(() -> {
			a.assertFalse(assustou(c), "o ensino assustou com a tocha na mão: " + recados(j));
			a.assertFalse(j.isDeadOrDying(), "o golpe do ensino matou: a vida " + j.getHealth());
		});
		a.startSequence()
				.thenWaitUntil(() -> a.assertTrue(x.golpesDados >= 2 && (c.isRemoved() || c.fase() == Fase.ENTERRANDO),
						"o ensino não bateu e foi embora: " + x.golpesDados + " golpes, a fase " + c.fase()))
				.thenExecute(() -> {
					a.assertTrue(x.golpesDados <= 3, "o ensino bateu demais: " + x.golpesDados);
					a.assertTrue(j.getHealth() >= 1.0F && nenhumRecado(j), "a vida " + j.getHealth() + ", " + recados(j));
					GameTestsV4Abrigo.tirar(a, c, j);
				})
				.thenSucceed();
	}

	/** Com a tocha na mão principal (ela atrás dele), a caçada de antes: o aviso e o bote da investida, e nenhum susto. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "j3_tocha_mao", timeoutTicks = 400)
	public void naoAssustaComATochaNaMao(GameTestHelper a) {
		tochaNaMao(a, InteractionHand.MAIN_HAND, 0x6240L);
	}

	/** Com a tocha na outra mão, o mesmo. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "j3_tocha_outra", timeoutTicks = 400)
	public void naoAssustaComATochaNaOutraMao(GameTestHelper a) {
		tochaNaMao(a, InteractionHand.OFF_HAND, 0x6250L);
	}

	static void tochaNaMao(GameTestHelper a, InteractionHand mao, long base) {
		ServerPlayer j = jogador(a);
		GameTestsV5.resistente(j);
		j.setItemInHand(mao, new ItemStack(Items.TORCH));
		CriaturaDoVirus c = criatura(a, 4, 0, base, 3);
		GameTestsV4Abrigo.aoFim(a, 400, c, j);
		a.runAfterDelay(LIGA, () -> cacar(c, j));
		a.onEachTick(() -> a.assertFalse(assustou(c) || !nenhumRecado(j), "o susto com a tocha na " + mao + ": " + recados(j)));
		a.startSequence()
				.thenWaitUntil(() -> a.assertTrue(c.caca().ultimoBote() >= 0L, "a investida não deu o bote: a fase " + c.fase()))
				.thenExecute(() -> GameTestsV4Abrigo.tirar(a, c, j))
				.thenSucceed();
	}

	/**
	 * Com a luz 4 nos olhos (a tocha posta a 10 blocos), não é o escuro: nenhum susto em 200 tiques de caça, e o controle: a investida chega ao
	 * bote nesse tempo (ela chegou perto; foi a luz que segurou o susto).
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "j3_luz_4", timeoutTicks = 400)
	public void naoAssustaComALuz4(GameTestHelper a) {
		ServerPlayer j = jogador(a);
		GameTestsV5.resistente(j);
		// os olhos no bloco (4, 1, 5): a tocha no chão em (4, 0, 14) fica a 1 + 9 = 10 blocos (a luz 14 cai 1 por bloco: 4)
		a.setBlock(new BlockPos(4, 0, 14), Blocks.TORCH);
		CriaturaDoVirus c = criatura(a, 4, 0, 0x6260L, 3);
		GameTestsV4Abrigo.aoFim(a, 400, c, j);
		nuncaAssusta(a, j, c, 200, "com a luz 4", true, () -> a.assertTrue(Percepcao.luzDeBlocoNosOlhos(j) == 4,
				"a luz de bloco nos olhos não é 4: " + Percepcao.luzDeBlocoNosOlhos(j)));
	}

	/** Perto da fogueira acesa (a 1 bloco dele), nenhum susto: a fogueira segura o bote, e a luz dela já tira o escuro. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "j3_fogueira", timeoutTicks = 400)
	public void naoAssustaPertoDaFogueiraAcesa(GameTestHelper a) {
		ServerPlayer j = jogador(a);
		GameTestsV5.resistente(j);
		BlockPos fogueira = new BlockPos(5, 0, 5);
		a.setBlock(fogueira, Blocks.CAMPFIRE.defaultBlockState());
		// a lenha da fogueira (a V4-p2: a fogueira acesa queima lenha), como o GameTestsV4.fogueiraSeguraOBote
		a.runAfterDelay(1, () -> Fogueiras.definirLenha(a.getLevel(), a.absolutePos(fogueira), 2 * Fogueiras.MINUTO));
		CriaturaDoVirus c = criatura(a, 4, 13, 0x6270L, 3);
		GameTestsV4Abrigo.aoFim(a, 400, c, j);
		nuncaAssusta(a, j, c, 200, "perto da fogueira", false, () -> a.assertFalse(Percepcao.semLuz(j),
				"a fogueira acesa a 1 bloco não ilumina os olhos dele: " + Percepcao.luzDeBlocoNosOlhos(j)));
		// a lista das fogueiras é da navegação dela (refeita a cada 10 tiques, com a IA ligada): no meio da caça, ela o segura
		a.runAfterDelay(LIGA + 100, () -> a.assertTrue(c.caca().fogueiraSegura(j), "a fogueira acesa não o segura"));
	}

	/**
	 * A FOGUEIRA SEGURA O SUSTO PELA RETA (a revisão independente, 28/11/2026): ele no escuro (a luz de bloco 2 nos olhos) e fora do raio, ela
	 * a 7 blocos dele e fora do raio, com a reta dela até ele pelo raio da fogueira acesa: nenhum susto enquanto a fogueira queima. Ela fica no
	 * lugar (o teste a devolve a cada tique), com a caça ligada. O controle: apagada a fogueira, no mesmo lugar, o susto abre. A fogueira é a
	 * das almas (a luz 10): com a comum (15), o escuro nos olhos pede 12 blocos dela, e uma reta de até 7 blocos que passe pelo raio (4 a 6)
	 * teria uma ponta dentro dele (a conta: a meia corda de um ponto a 12 blocos já passa de 10).
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "j3_fogueira_reta", timeoutTicks = 400)
	public void aFogueiraSeguraOSustoPelaReta(GameTestHelper a) {
		GameTestsV4.limpar(a);
		GameTestsV4Abrigo.arena(a);
		ServerPlayer j = GameTestsV4Abrigo.jogador(a, 5.5, 0, 12.5);
		BlockPos fogueira = new BlockPos(2, 0, 8);
		a.setBlock(fogueira, Blocks.SOUL_CAMPFIRE.defaultBlockState());
		a.runAfterDelay(1, () -> Fogueiras.definirLenha(a.getLevel(), a.absolutePos(fogueira), 2 * Fogueiras.MINUTO));
		// a semente que ataca com o raio 4: a reta x = 5,5 passa a 3 blocos do meio da fogueira; as pontas, a 4,5 (fora do raio)
		CriaturaDoVirus c = GameTestsV4Abrigo.criatura(a, 5, 0, 5, GameTestsV4.sementeQueAtaca(0x6310L, 4, false), 3);
		ContextoDaNoite.definirNoite(c, 3, false);
		c.setNoAi(true);
		Vec3 lugar = c.position();
		GameTestsV4Abrigo.aoFim(a, 400, c, j);
		UUID u = j.getUUID();
		AtomicBoolean ligada = new AtomicBoolean(false);
		AtomicBoolean apagada = new AtomicBoolean(false);
		a.runAfterDelay(LIGA, () -> {
			a.assertTrue(Percepcao.semLuz(j), "ele não está no escuro: a luz de bloco nos olhos " + Percepcao.luzDeBlocoNosOlhos(j));
			cacar(c, j);
			ligada.set(true);
		});
		a.onEachTick(() -> {
			// ela fica no lugar (a geometria da reta), com a caça ligada
			c.moveTo(lugar.x, lugar.y, lugar.z, c.getYRot(), c.getXRot());
			c.setDeltaMovement(Vec3.ZERO);
			if (ligada.get() && !apagada.get()) {
				a.assertFalse(assustou(c), "o susto saiu com a fogueira acesa: " + recados(j));
				a.assertTrue(RedeDoSusto.envios(u, RedeDoSusto.AVISO) == 0, "o aviso do susto com a fogueira acesa: " + recados(j));
			}
		});
		a.runAfterDelay(LIGA + 60, () -> {
			// tudo abre o susto, menos a fogueira pela reta
			BlockPos f = a.absolutePos(fogueira);
			BlockPos dele = j.blockPosition();
			BlockPos dela = c.blockPosition();
			int raio = c.caca().raioDaFogueira();
			a.assertTrue(raio == 4, "o raio da semente: " + raio);
			a.assertFalse(CustosDoCaminho.dentroDoRaio(dele.getX(), dele.getY(), dele.getZ(), f.getX(), f.getY(), f.getZ(), raio), "ele no raio");
			a.assertFalse(CustosDoCaminho.dentroDoRaio(dela.getX(), dela.getY(), dela.getZ(), f.getX(), f.getY(), f.getZ(), raio), "ela no raio");
			a.assertTrue(c.caca().fogueiraSegura(j), "a fogueira não o segura pela reta");
			a.assertTrue(Percepcao.semLuz(j) && Percepcao.ve(c, j) && Percepcao.linhaDoGolpe(c, j), "o escuro, a vista ou a linha do golpe falta");
			a.assertTrue(c.distanceTo(j) <= 7.0, "ela longe: " + c.distanceTo(j));
		});
		a.runAfterDelay(LIGA + 100, () -> {
			apagada.set(true);
			a.setBlock(fogueira, Blocks.AIR);
		});
		a.startSequence()
				.thenWaitUntil(() -> a.assertTrue(apagada.get() && RedeDoSusto.envios(u, RedeDoSusto.AVISO) >= 1,
						"o controle: apagada a fogueira, no mesmo lugar, o susto não abriu: " + recados(j)))
				.thenExecute(() -> GameTestsV4Abrigo.tirar(a, c, j))
				.thenSucceed();
	}

	/** Através do painel de vidro (ela o vê, mas não há a linha do golpe), nenhum susto. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "j3_vidro", timeoutTicks = 400)
	public void naoAssustaAtravesDoVidro(GameTestHelper a) {
		atravesDe(a, true, 0x6280L);
	}

	/** Através da parede de pedregulho (ela o sente pelo faro), nenhum susto. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "j3_parede", timeoutTicks = 400)
	public void naoAssustaAtravesDaParede(GameTestHelper a) {
		atravesDe(a, false, 0x6290L);
	}

	/**
	 * O jogador na célula fechada e escura (o anel de pedregulho de 2 de altura e o teto, gerados: nada posto para roer), e ela colada por
	 * fora, na frente: ela o percebe (o faro; com o painel, a vista), mas a linha do golpe está cortada. A geometria do
	 * {@code GameTestsV4.paredeEntreEles}.
	 */
	static void atravesDe(GameTestHelper a, boolean painel, long base) {
		ServerPlayer j = jogador(a);
		GameTestsV5.resistente(j);
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				if (dx != 0 || dz != 0) {
					for (int y = 0; y <= 1; y++) {
						a.setBlock(new BlockPos(4 + dx, y, 4 + dz), Blocks.COBBLESTONE);
					}
				}
				a.setBlock(new BlockPos(4 + dx, 2, 4 + dz), Blocks.COBBLESTONE);
			}
		}
		if (painel) {
			BlockState vidro = Blocks.GLASS_PANE.defaultBlockState().setValue(IronBarsBlock.EAST, true).setValue(IronBarsBlock.WEST, true);
			for (int y = 0; y <= 1; y++) {
				a.setBlock(new BlockPos(4, y, 5), vidro);
			}
		}
		GameTestsV4.por(a, j, new BlockPos(4, 0, 4), 0.0F);
		CriaturaDoVirus c = criatura(a, 4, 6, base, 2);
		GameTestsV4Abrigo.aoFim(a, 400, c, j);
		nuncaAssusta(a, j, c, 200, painel ? "através do vidro" : "através da parede", false, () -> {
			a.assertTrue(Percepcao.semLuz(j), "a célula não está escura: " + Percepcao.luzDeBlocoNosOlhos(j));
			a.assertTrue(Percepcao.ve(c, j), "ela não o percebe através " + (painel ? "do vidro" : "da parede"));
			a.assertFalse(Percepcao.linhaDoGolpe(c, j), "a linha do golpe passa");
		});
	}

	/** A armadura de diamante com a Proteção IV, a Resistência V e o escudo erguido não salvam do susto. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "j3_armadura", timeoutTicks = 400)
	public void aArmaduraEAResistenciaNaoSalvam(GameTestHelper a) {
		GameTestsV4.limpar(a);
		GameTestsV4Abrigo.arena(a);
		ServerPlayer j = GameTestsV4.jogadorDeEscudo(a, new AtomicBoolean(true));
		j.getInventory().clearContent();
		GameTestsV4.por(a, j, new BlockPos(4, 0, 5), 0.0F);
		vestir(j, EquipmentSlot.HEAD, Items.DIAMOND_HELMET);
		vestir(j, EquipmentSlot.CHEST, Items.DIAMOND_CHESTPLATE);
		vestir(j, EquipmentSlot.LEGS, Items.DIAMOND_LEGGINGS);
		vestir(j, EquipmentSlot.FEET, Items.DIAMOND_BOOTS);
		j.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100_000, 4, false, false));
		j.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.SHIELD));
		j.startUsingItem(InteractionHand.OFF_HAND);
		CriaturaDoVirus c = criatura(a, 4, 11, 0x62A0L, 3);
		GameTestsV4Abrigo.aoFim(a, 400, c, j);
		a.runAfterDelay(LIGA, () -> {
			a.assertTrue(j.getArmorValue() >= 20, "a armadura de diamante: " + j.getArmorValue());
			a.assertTrue(j.isBlocking(), "o escudo não está erguido");
			cacar(c, j);
		});
		a.startSequence()
				.thenWaitUntil(() -> a.assertTrue(j.isDeadOrDying(), "a armadura, o escudo e a Resistência V o salvaram: " + recados(j)))
				.thenExecute(() -> {
					morreuDeSusto(a, j, c);
					GameTestsV4Abrigo.tirar(a, c, j);
				})
				.thenSucceed();
	}

	/** O fogo nela durante o aviso cancela o susto: ela foge (a fraqueza), o FIM vai à vítima, nenhuma cena e ninguém morre. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "j3_fogo", timeoutTicks = 400)
	public void oFogoNelaNoAvisoCancelaOSusto(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		ServerPlayer j = jogador(a);
		CriaturaDoVirus c = criatura(a, 4, 11, 0x62B0L, 3);
		GameTestsV4Abrigo.aoFim(a, 400, c, j);
		a.runAfterDelay(LIGA, () -> cacar(c, j));
		a.startSequence()
				.thenWaitUntil(() -> a.assertTrue(RedeDoSusto.envios(j.getUUID(), RedeDoSusto.AVISO) >= 1, "o aviso do susto não começou: " + c.fase()))
				.thenExecute(() -> {
					a.assertTrue(RedeDoSusto.envios(j.getUUID(), RedeDoSusto.CENA) == 0, "a cena saiu antes do fogo");
					a.assertTrue(c.hurt(level.damageSources().onFire(), 1.0F), "o fogo não a feriu");
					a.assertTrue(c.fase() == Fase.FUGINDO, "o fogo não a fez fugir: " + c.fase());
				})
				.thenWaitUntil(() -> a.assertTrue(RedeDoSusto.envios(j.getUUID(), RedeDoSusto.FIM) >= 1, "o FIM não foi à vítima: " + recados(j)))
				.thenExecute(() -> {
					a.assertFalse(assustou(c), "o susto saiu depois do fogo");
					a.assertTrue(RedeDoSusto.envios(j.getUUID(), RedeDoSusto.CENA) == 0, "a cena saiu depois do fogo: " + recados(j));
					a.assertFalse(j.isDeadOrDying(), "ele morreu com o fogo nela");
				})
				.thenExecuteAfter(20, () -> {
					a.assertFalse(assustou(c) || j.isDeadOrDying(), "o susto voltou depois do fogo");
					GameTestsV4Abrigo.tirar(a, c, j);
				})
				.thenSucceed();
	}

	/**
	 * O modo de medida (com a graça) conta a morte virtual do susto: a vida que vale vai a zero (as tags de dano valem no dano virtual), a
	 * morte virtual sai, ele fica vivo no lugar, a graça vem (ela se enterra) e o FIM desfaz a cena dele.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "j3_medida", timeoutTicks = 400)
	public void oModoDeMedidaContaOSusto(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		ServerPlayer j = jogador(a);
		GameTestsV5.resistente(j);
		CriaturaDoVirus c = criatura(a, 4, 11, 0x62C0L, 3);
		GameTestsV4Abrigo.aoFim(a, 400, c, j);
		a.runAfterDelay(LIGA, () -> {
			ModoDeMedida.ligar(true, true);
			cacar(c, j);
		});
		a.startSequence()
				.thenWaitUntil(() -> {
					ModoDeMedida.DoJogador d = ModoDeMedida.doJogador(j.getUUID());
					a.assertTrue(d != null && d.mortesVirtuais >= 1, "a morte virtual do susto não saiu: " + recados(j));
				})
				.thenExecute(() -> {
					a.assertTrue(ModoDeMedida.doJogador(j.getUUID()).mortesVirtuais == 1, "mais de uma morte virtual");
					a.assertFalse(j.isDeadOrDying(), "a morte de verdade no modo de medida");
					a.assertTrue(assustou(c), "a morte virtual sem o 108");
					a.assertTrue(DiretorDaNoite.emGraca(level, j.getUUID()), "a morte virtual do susto não deu a graça");
					a.assertTrue(RedeDoSusto.envios(j.getUUID(), RedeDoSusto.FIM) >= 1, "sem a morte de verdade, o FIM não desfez a cena: " + recados(j));
				})
				.thenWaitUntil(() -> a.assertTrue(c.isRemoved() || c.fase() == Fase.ENTERRANDO || c.fase() == Fase.SUMIDA, "ela não se enterrou: "
						+ c.fase()))
				.thenExecute(() -> {
					ModoDeMedida.ligar(false);
					TesteDoDiretor.esquecer(level, j.getUUID());
					GameTestsV4Abrigo.tirar(a, c, j);
				})
				.thenSucceed();
	}

	/** Com 2 jogadores no escuro, o pacote do susto só vai à vítima; o outro não recebe nada. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "j3_dois", timeoutTicks = 400)
	public void comDoisJogadoresOPacoteSoVaiAVitima(GameTestHelper a) {
		ServerPlayer j = jogador(a);
		ServerPlayer outro = GameTestsV4Abrigo.jogador(a, 9.5, 0, 5.5);
		CriaturaDoVirus c = criatura(a, 4, 11, 0x62D0L, 3);
		GameTestsV4Abrigo.aoFim(a, 400, c, j, outro);
		a.runAfterDelay(LIGA, () -> cacar(c, j));
		a.startSequence()
				.thenWaitUntil(() -> a.assertTrue(j.isDeadOrDying() || outro.isDeadOrDying(), "ninguém morreu: " + recados(j) + " / " + recados(outro)))
				.thenExecute(() -> {
					ServerPlayer vitima = j.isDeadOrDying() ? j : outro;
					ServerPlayer vivo = vitima == j ? outro : j;
					morreuDeSusto(a, vitima, c);
					a.assertTrue(nenhumRecado(vivo), "o outro jogador recebeu o susto: " + recados(vivo));
					a.assertFalse(vivo.isDeadOrDying(), "o outro morreu junto");
					c.discard();
					GameTestsV4Abrigo.tirar(a, c, j, outro);
				})
				.thenSucceed();
	}

	/**
	 * O BOTE QUE NÃO CHEGA, NO ESCURO (a revisão independente, 28/11/2026): ele corre para longe a 5,6 blocos/s do 1º aviso ao FIM, o bote não
	 * o alcança, e vem o RECOBRAR (ela só segue). Do começo até o susto voltar (o 2º aviso): nenhum giro (o 102), nenhum bote da investida (o
	 * 100) e nenhum dano. Depois, o susto que voltou mata.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "j3_bote_falha", timeoutTicks = 500)
	public void oBoteQueNaoChegaRecobraSemGolpe(GameTestHelper a) {
		GameTestsV4.limpar(a);
		GameTestsV4Abrigo.arena(a);
		ServerPlayer j = GameTestsV4Abrigo.jogador(a, 4.5, 0, 7.5);
		CriaturaDoVirus c = criatura(a, 4, 2, 0x62F0L, 3);
		GameTestsV4Abrigo.aoFim(a, 500, c, j);
		float cheia = j.getMaxHealth();
		double fimDoChao = a.absolutePos(BlockPos.ZERO).getZ() + 22.0;
		UUID u = j.getUUID();
		AtomicBoolean ligada = new AtomicBoolean(false);
		a.runAfterDelay(LIGA, () -> {
			a.assertTrue(Percepcao.semLuz(j), "ele não está no escuro");
			cacar(c, j);
			ligada.set(true);
		});
		a.onEachTick(() -> {
			if (!ligada.get()) {
				return;
			}
			int avisos = RedeDoSusto.envios(u, RedeDoSusto.AVISO);
			int fins = RedeDoSusto.envios(u, RedeDoSusto.FIM);
			if (avisos < 2) {
				a.assertTrue(c.emitidoEm(EventosDaCriatura.GIRO) < 0L, "o giro da investida (o 102) no escuro: " + recados(j));
				a.assertTrue(c.emitidoEm(EventosDaCriatura.BOTE) < 0L, "o bote da investida (o 100) no escuro: " + recados(j));
				a.assertTrue(j.getHealth() >= cheia && !j.isDeadOrDying(), "um golpe antes de o susto voltar: a vida " + j.getHealth() + ", "
						+ recados(j));
			}
			if (avisos == 1 && fins == 0 && j.getZ() < fimDoChao) {
				// ele corre para longe dela (+z), a 5,6 blocos/s, do 1º aviso até o FIM do bote que não chegou
				j.moveTo(j.getX(), j.getY(), j.getZ() + 0.28, j.getYRot(), j.getXRot());
			}
		});
		a.startSequence()
				.thenWaitUntil(() -> a.assertTrue(RedeDoSusto.envios(u, RedeDoSusto.FIM) >= 1, "o bote chegou, ou o susto não abriu: " + recados(j)
						+ ", a fase " + c.fase()))
				.thenExecute(() -> a.assertFalse(assustou(c), "o susto saiu no bote que devia falhar: " + recados(j)))
				.thenWaitUntil(() -> a.assertTrue(RedeDoSusto.envios(u, RedeDoSusto.AVISO) >= 2, "o susto não voltou depois do recobrar: " + recados(j)
						+ ", a fase " + c.fase() + String.format(Locale.ROOT, ", a %.1f blocos", c.distanceTo(j))))
				.thenWaitUntil(() -> a.assertTrue(j.isDeadOrDying(), "o susto que voltou não matou: " + recados(j)))
				.thenExecute(() -> {
					DamageSource f = j.getLastDamageSource();
					a.assertTrue(f != null && f.is(DanoDaCriatura.SUSTO), "a morte não foi pelo susto: " + (f == null ? "nenhuma fonte" : f.getMsgId()));
					a.assertTrue(RedeDoSusto.envios(u, RedeDoSusto.CENA) == 1, "as cenas: " + recados(j));
					GameTestsV4Abrigo.tirar(a, c, j);
				})
				.thenSucceed();
	}

	/**
	 * A CHEGADA NO ESCURO (a revisão independente, 28/11/2026): ela começa a 15,5 blocos (no escuro, a vista dela vai a 8), chega pela
	 * investida e, perto, o susto abre antes de a investida avisar: nenhum giro (o 102) nem bote da investida (o 100) do começo à morte. A
	 * folga do abrir e o "vendo-o" de agora cobrem o tique ímpar (a investida tica a cada tique; a troca de meta, nos pares).
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "j3_chegando", timeoutTicks = 600)
	public void aChegadaNoEscuroNaoAvisaAntes(GameTestHelper a) {
		ServerPlayer j = jogador(a);
		CriaturaDoVirus c = criatura(a, 4, 21, 0x6300L, 3);
		GameTestsV4Abrigo.aoFim(a, 600, c, j);
		AtomicBoolean ligada = new AtomicBoolean(false);
		a.runAfterDelay(LIGA, () -> {
			a.assertTrue(Percepcao.semLuz(j), "ele não está no escuro");
			a.assertFalse(Percepcao.ve(c, j), "ela já o vê de longe");
			cacar(c, j);
			ligada.set(true);
		});
		a.onEachTick(() -> {
			if (ligada.get()) {
				a.assertTrue(c.emitidoEm(EventosDaCriatura.GIRO) < 0L, "a investida avisou (o 102) antes do susto: " + recados(j)
						+ String.format(Locale.ROOT, ", a %.1f blocos", c.distanceTo(j)));
				a.assertTrue(c.emitidoEm(EventosDaCriatura.BOTE) < 0L, "o bote da investida (o 100) no escuro: " + recados(j));
			}
		});
		a.startSequence()
				.thenWaitUntil(() -> a.assertTrue(j.isDeadOrDying(), "ainda vivo: " + recados(j) + ", a fase " + c.fase()
						+ String.format(Locale.ROOT, ", a %.1f blocos", c.distanceTo(j))))
				.thenExecute(() -> {
					morreuDeSusto(a, j, c);
					GameTestsV4Abrigo.tirar(a, c, j);
				})
				.thenSucceed();
	}

	/** Com a regra desligada, a caçada de antes no escuro: o aviso e o bote da investida, e nenhum susto. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "j3_sem_regra", timeoutTicks = 400)
	public void semARegraNaoAssusta(GameTestHelper a) {
		ServerPlayer j = jogador(a);
		GameTestsV5.resistente(j);
		CriaturaDoVirus c = criatura(a, 4, 11, 0x62E0L, 3);
		GameTestsV4Abrigo.aoFim(a, 400, c, j);
		a.runAfterDelay(LIGA, () -> {
			a.assertFalse(RegraDoSusto.ligado(a.getLevel()), "a regra ligada no lote sem a regra");
			cacar(c, j);
		});
		a.onEachTick(() -> a.assertFalse(assustou(c) || !nenhumRecado(j), "o susto com a regra desligada: " + recados(j)));
		a.startSequence()
				.thenWaitUntil(() -> a.assertTrue(c.caca().ultimoBote() >= 0L, "a investida não deu o bote no escuro: a fase " + c.fase()))
				.thenExecute(() -> GameTestsV4Abrigo.tirar(a, c, j))
				.thenSucceed();
	}
}
