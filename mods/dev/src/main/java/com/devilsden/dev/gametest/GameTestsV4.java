package com.devilsden.dev.gametest;

import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.entidade.MaquinaDaCriatura;
import com.devilsden.criaturas.entidade.Ordem;
import com.devilsden.criaturas.genoma.Genomas;
import com.devilsden.criaturas.genoma.Marcas;
import com.devilsden.criaturas.goals.caca.Caca;
import com.devilsden.criaturas.goals.caca.JeitoDaCaca;
import com.devilsden.criaturas.percepcao.Percepcao;
import com.mojang.authlib.GameProfile;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Os GameTests da V4, pacote 1: a caça (a {@code lista-v4p1.md}, a seção 6). A família dev-gt-v4: SÓ o pacote 1 da V4 escreve aqui; o pacote 2
 * (o abrigo) escreve na {@code GameTestsV4Abrigo}.
 * <p>
 * Rodam no trem, depois do build: {@code gradlew.bat :dev:runGametest} (um mundo plano novo, de dia, sem o diretor: cada teste põe a
 * meia-noite, {@link #noite}, porque ao ar livre de dia a criatura se enterra). CADA TESTE NUM LOTE
 * PRÓPRIO (o integrador, 20/11/2026 ~02:35): com as metas da caça, a criatura percebe e caça qualquer jogador em sobrevivência perto, e
 * dois testes no mesmo lote rodam juntos, lado a lado. Cada teste tira, no começo, as criaturas que outros testes deixaram no mundo
 * ({@link #limpar}) e, no fim, as suas.
 * <p>
 * Nenhum teste afirma tempo de relógio: os tempos são em tiques do jogo, lidos da máquina ou contados; os longos (os 45 a 120 s do fogo) são
 * lidos e depois encurtados ({@code encurtarFase}).
 */
public class GameTestsV4 implements FabricGameTest {
	/** A semente de partida da busca por um temperamento (a mesma em toda máquina). */
	static final long SEMENTE_BASE = 20261120L;

	// ---------------------------------------------------------------- os ajudantes

	/** A 1ª semente a partir da base com o temperamento pedido (o gene da V2). */
	static long sementeDoJeito(JeitoDaCaca... jeitos) {
		for (long s = SEMENTE_BASE; ; s++) {
			JeitoDaCaca j = JeitoDaCaca.de(Genomas.sortear(s));
			for (JeitoDaCaca quero : jeitos) {
				if (j == quero) {
					return s;
				}
			}
		}
	}

	/**
	 * Tira do mundo as criaturas a até 160 blocos do teste que não são as deste teste (as que outros testes deixaram); sem nenhuma para
	 * manter (a 1ª chamada, antes de pôr o jogador), também os jogadores de teste que outros testes deixaram (os lotes rodam um depois do
	 * outro: nenhum outro teste roda junto com o deste lote).
	 */
	static void limpar(GameTestHelper ajudante, CriaturaDoVirus... manter) {
		ServerLevel level = ajudante.getLevel();
		BlockPos o = ajudante.absolutePos(BlockPos.ZERO);
		AABB caixa = new AABB(o).inflate(160.0);
		if (manter.length == 0) {
			for (ServerPlayer p : java.util.List.copyOf(level.players())) {
				String nome = p.getGameProfile().getName();
				if ((nome.startsWith("teste-") || nome.startsWith("test-mock")) && caixa.contains(p.position())) {
					level.getServer().getPlayerList().remove(p);
				}
			}
		}
		for (CriaturaDoVirus c : level.getEntities(CriaturaDoVirus.TIPO, caixa, e -> true)) {
			boolean minha = false;
			for (CriaturaDoVirus m : manter) {
				minha |= m == c;
			}
			if (!minha) {
				c.discard();
			}
		}
	}

	/**
	 * A meia-noite (18.000): o mundo do GameTest é de dia, e a criatura ao ar livre de dia se enterra (o sol, a fraqueza). O relógio vale para
	 * o mundo todo: por isso cada teste com criatura vai num lote só dele. Daqui ao fim da faixa da noite (23.459) há mais de 5.000 tiques.
	 */
	static void noite(GameTestHelper ajudante) {
		ajudante.getLevel().setDayTime(18_000L);
	}

	/** O fim do teste: tira as criaturas e os jogadores dele. */
	static void fim(GameTestHelper ajudante, ServerPlayer jogador, CriaturaDoVirus... criaturas) {
		for (CriaturaDoVirus c : criaturas) {
			if (!c.isRemoved()) {
				c.discard();
			}
		}
		if (jogador != null && !jogador.isRemoved()) {
			GameTestsV0.remover(ajudante, jogador);
		}
	}

	/**
	 * O chão de pedra na altura 0 do teste, de (x0, z0) a (x1, z1): o jogador de teste não tica (a conexão é falsa), então não cai, e fica
	 * parado onde é posto. Posto em y = 1 sem chão, ele fica no ar, um bloco acima da grama, e o caminho até ele não fecha: o abrigo (o pacote
	 * 2) lê isso como o jogador fora de alcance e cava até ele (a trapaça do buraco) em vez de a caça dar o bote (o 6º expresso, 20/11/2026: o
	 * escudo nunca desarmado). Com o chão, o jogador fica de pé na mesma altura da criatura, e o caminho fecha.
	 */
	static void chao(GameTestHelper ajudante, int x0, int z0, int x1, int z1) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				ajudante.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
			}
		}
	}

	/** O jogador de teste num ponto relativo, olhando para o giro dado (0: para +z). */
	static ServerPlayer jogadorEm(GameTestHelper ajudante, BlockPos relativo, float giro) {
		ServerPlayer jogador = GameTestsV0.jogadorEmSobrevivencia(ajudante);
		por(ajudante, jogador, relativo, giro);
		return jogador;
	}

	static void por(GameTestHelper ajudante, ServerPlayer jogador, BlockPos relativo, float giro) {
		BlockPos p = ajudante.absolutePos(relativo);
		jogador.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, giro, 0.0F);
		jogador.setYHeadRot(giro);
		jogador.setYBodyRot(giro);
	}

	/** Uma criatura caçando o jogador (a semente antes do addFreshEntity, como o diretor). */
	static CriaturaDoVirus cacando(GameTestHelper ajudante, BlockPos relativo, long semente, ServerPlayer jogador) {
		CriaturaDoVirus c = GameTestsV0.criatura(ajudante, relativo, semente);
		c.setTarget(jogador);
		c.ordenar(Ordem.CACAR);
		return c;
	}

	/**
	 * Veste a peça e já aplica os atributos dela (a armadura): o jogo só os aplica no tique do ser vivo ({@code LivingEntity.tick}, o
	 * {@code detectEquipmentUpdates}, {@code :2252} e {@code :2344-2389}), e o jogador de teste não tica (a conexão é falsa: o {@code doTick}
	 * nunca roda). Sem isto, a armadura vestida não protege (o 3º expresso, 20/11/2026: o golpe com e sem a armadura saiu igual).
	 */
	static void vestir(ServerPlayer jogador, EquipmentSlot encaixe, net.minecraft.world.item.Item peca) {
		ItemStack item = new ItemStack(peca);
		jogador.setItemSlot(encaixe, item);
		jogador.getAttributes().addTransientAttributeModifiers(item.getAttributeModifiers(encaixe));
	}

	/** Um jogador em sobrevivência que ergue o escudo de verdade (o {@code isBlocking} sem os 5 tiques do uso: o jogador de teste não tica). */
	static ServerPlayer jogadorDeEscudo(GameTestHelper ajudante, AtomicBoolean erguido) {
		ServerLevel level = ajudante.getLevel();
		ServerPlayer jogador = new ServerPlayer(level.getServer(), level, new GameProfile(UUID.randomUUID(), "teste-escudo")) {
			@Override
			public boolean isSpectator() {
				return false;
			}

			@Override
			public boolean isCreative() {
				return false;
			}

			@Override
			public boolean isBlocking() {
				return erguido.get() && this.isUsingItem() && this.getUseItem().is(Items.SHIELD);
			}
		};
		level.getServer().getPlayerList().placeNewPlayer(new Connection(PacketFlow.SERVERBOUND), jogador);
		jogador.setGameMode(GameType.SURVIVAL);
		return jogador;
	}

	// ---------------------------------------------------------------- o atordoado (A-G1 a A-G4)

	/** A-G1: a barra no piso com menos de 40 na janela é o ACUMULADO: 4 a 8 s caída, o levantar, a CACA com o mesmo alvo; a volta mudada. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4_acumulado", timeoutTicks = 400)
	public void atordoaPeloAcumuladoEVoltaMudada(GameTestHelper ajudante) {
		limpar(ajudante);
		noite(ajudante);
		chao(ajudante, -2, -2, 4, 9);
		ServerPlayer jogador = jogadorEm(ajudante, new BlockPos(1, 1, 1), 0.0F);
		CriaturaDoVirus c = cacando(ajudante, new BlockPos(1, 1, 6), 4101L, jogador);
		limpar(ajudante, c);
		c.hurt(ajudante.getLevel().damageSources().playerAttack(jogador), 39.0F);
		ajudante.assertTrue(c.fase() == Fase.ATORDOADA, "39 de uma vez não atordoou: " + c.fase());
		ajudante.assertTrue(c.degrau() == MaquinaDaCriatura.Degrau.ACUMULADO, "o degrau: " + c.degrau());
		ajudante.assertTrue(c.tiquesDaFase() >= MaquinaDaCriatura.ATORDOADO_MIN && c.tiquesDaFase() <= MaquinaDaCriatura.ATORDOADO_MAX,
				"o acumulado de 80 a 160 tiques: " + c.tiquesDaFase());
		ajudante.succeedWhen(() -> {
			ajudante.assertTrue(c.fase() == Fase.CACA, "ainda " + c.fase());
			ajudante.assertTrue(c.getTarget() == jogador, "não retomou o alvo");
			ajudante.assertTrue(c.getHealth() == c.getMaxHealth(), "a vida não voltou cheia: " + c.getHealth());
			ajudante.assertTrue(Marcas.voltas(c.volta()) == 1, "as voltas: " + c.volta());
			ajudante.assertTrue(Marcas.queimas(c.volta()) == 0 && Marcas.grandes(c.volta()) == 0, "o acumulado marcou como fogo ou grande: " + c.volta());
			ajudante.assertTrue(c.caca().imune(Caca.Classe.DANO), "a imunidade do dano não começou na volta");
			fim(ajudante, jogador, c);
		});
	}

	/** A-G2: o DANO GRANDE (60 de uma vez): cai, se enterra, some (invisível, invulnerável), sai da terra perto do alvo e caça. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4_grande", timeoutTicks = 600)
	public void oDanoGrandeSeEnterraEVolta(GameTestHelper ajudante) {
		limpar(ajudante);
		noite(ajudante);
		chao(ajudante, -2, -2, 4, 9);
		ServerPlayer jogador = jogadorEm(ajudante, new BlockPos(1, 1, 1), 0.0F);
		CriaturaDoVirus c = cacando(ajudante, new BlockPos(1, 1, 6), 4102L, jogador);
		limpar(ajudante, c);
		c.hurt(ajudante.getLevel().damageSources().playerAttack(jogador), 60.0F);
		ajudante.assertTrue(c.fase() == Fase.ATORDOADA && c.degrau() == MaquinaDaCriatura.Degrau.GRANDE, "o grande: " + c.fase() + " " + c.degrau());
		ajudante.assertTrue(c.isAlive() && !c.isRemoved(), "o grande a matou");
		ajudante.startSequence()
				.thenWaitUntil(() -> ajudante.assertTrue(c.fase() == Fase.SUMIDA, "ainda não sumiu: " + c.fase()))
				.thenExecute(() -> {
					ajudante.assertTrue(c.isInvisible(), "sumida e visível");
					ajudante.assertFalse(c.isPickable(), "sumida e alvo do clique");
					ajudante.assertFalse(c.hurt(ajudante.getLevel().damageSources().playerAttack(jogador), 5.0F), "sumida e ferida");
					int sumida = c.tiquesDaFase();
					ajudante.assertTrue(sumida >= 20 && sumida <= Caca.GRANDE_TOTAL_MAX, "o tempo sumida do grande: " + sumida);
					c.encurtarFase(5);
				})
				.thenWaitUntil(() -> ajudante.assertTrue(c.fase() == Fase.EMERGINDO, "não saiu da terra: " + c.fase()))
				.thenExecute(() -> {
					ajudante.assertFalse(c.isInvisible(), "saindo da terra e invisível");
					double d = c.distanceTo(jogador);
					ajudante.assertTrue(d >= 6.0 && d <= 30.0, "a volta longe do alvo: " + d);
					ajudante.assertTrue(c.getHealth() == c.getMaxHealth(), "a vida não voltou cheia");
					ajudante.assertTrue(Marcas.grandes(c.volta()) == 1, "os grandes (a marca do atordoar da V2): " + c.volta());
					ajudante.assertTrue(Marcas.voltas(c.volta()) == 1, "a volta (a marca do levantar da V2): " + c.volta());
				})
				.thenWaitUntil(() -> ajudante.assertTrue(c.fase() == Fase.CACA, "não voltou a caçar: " + c.fase()))
				.thenExecute(() -> {
					ajudante.assertTrue(c.getTarget() == jogador, "não retomou o alvo");
					fim(ajudante, jogador, c);
				})
				.thenSucceed();
	}

	/**
	 * A-G3: o FOGO atordoa mais e repete menos: o fogo, sem esperar a barra, grita, foge, se enterra e some ≥ 45 s (900 tiques); volta
	 * QUEIMADA; o fogo na imunidade é "sem efeito"; a 2ª vez na mesma noite some × 0,75 (e ≥ 20 s).
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4_fogo", timeoutTicks = 1200)
	public void oFogoAtordoaMaisERepeteMenos(GameTestHelper ajudante) {
		limpar(ajudante);
		noite(ajudante);
		chao(ajudante, -2, -2, 4, 9);
		ServerPlayer jogador = jogadorEm(ajudante, new BlockPos(1, 1, 1), 0.0F);
		CriaturaDoVirus c = cacando(ajudante, new BlockPos(1, 1, 6), 4103L, jogador);
		limpar(ajudante, c);
		var danos = ajudante.getLevel().damageSources();
		int[] sumidas = new int[2];
		c.hurt(danos.onFire(), 1.0F);
		ajudante.assertTrue(c.fase() == Fase.FUGINDO, "o fogo não a fez fugir: " + c.fase());
		ajudante.assertTrue(c.degrau() == MaquinaDaCriatura.Degrau.FOGO, "o degrau: " + c.degrau());
		ajudante.assertTrue(Marcas.tem(c.marcas(), Marcas.QUEIMADA), "sem a marca QUEIMADA");
		ajudante.startSequence()
				.thenWaitUntil(() -> ajudante.assertTrue(c.fase() == Fase.SUMIDA, "a 1ª vez ainda não sumiu: " + c.fase()))
				.thenExecute(() -> {
					sumidas[0] = c.tiquesDaFase();
					ajudante.assertTrue(sumidas[0] >= Caca.FOGO_MIN - 1 && sumidas[0] <= Caca.FOGO_MAX, "a 1ª vez some 45 a 120 s: " + sumidas[0]);
					ajudante.assertTrue(sumidas[0] > MaquinaDaCriatura.ATORDOADO_MAX, "o fogo não atordoa mais que o acumulado");
					ajudante.assertFalse(c.isOnFire(), "enterrada e pegando fogo");
					c.encurtarFase(5);
				})
				.thenWaitUntil(() -> ajudante.assertTrue(c.fase() == Fase.CACA || c.fase() == Fase.PROCURA, "não voltou: " + c.fase()))
				.thenExecute(() -> {
					ajudante.assertTrue(Marcas.queimas(c.volta()) == 1, "as queimas (a marca do atordoar da V2): " + c.volta());
					ajudante.assertTrue(Marcas.crosta(c.volta()) >= Marcas.CROSTA_MIN, "a crosta do fogo: " + c.volta());
					ajudante.assertTrue(c.caca().imune(Caca.Classe.FOGO), "sem a imunidade do fogo na volta");
					// o fogo na imunidade: sem efeito
					ajudante.assertFalse(c.hurt(danos.inFire(), 1.0F), "o fogo na imunidade feriu");
					ajudante.assertTrue(c.fase() == Fase.CACA || c.fase() == Fase.PROCURA, "o fogo na imunidade atordoou: " + c.fase());
				})
				.thenWaitUntil(() -> ajudante.assertFalse(c.caca().imune(Caca.Classe.FOGO), "a imunidade do fogo não acabou"))
				.thenExecute(() -> {
					ajudante.assertTrue(c.hurt(danos.onFire(), 1.0F), "a 2ª vez o fogo não feriu");
					ajudante.assertTrue(c.fase() == Fase.FUGINDO, "a 2ª vez não fugiu: " + c.fase());
				})
				.thenWaitUntil(() -> ajudante.assertTrue(c.fase() == Fase.SUMIDA, "a 2ª vez ainda não sumiu: " + c.fase()))
				.thenExecute(() -> {
					sumidas[1] = c.tiquesDaFase();
					ajudante.assertTrue(sumidas[1] >= Caca.FOGO_PISO, "o mínimo de 20 s: " + sumidas[1]);
					ajudante.assertTrue(sumidas[1] <= Math.round(Caca.FOGO_MAX * Caca.FOGO_REPETE),
							"a 2ª vez da noite não caiu 25%: " + sumidas[1]);
					ajudante.assertTrue(sumidas[1] >= Math.round(Caca.FOGO_MIN * Caca.FOGO_REPETE) - 1, "a 2ª vez caiu demais: " + sumidas[1]);
					fim(ajudante, jogador, c);
				})
				.thenSucceed();
	}

	/** A-G4: o golpe "sem efeito": na imunidade do dano, a espada não fere (a vida igual); o fogo, de outra classe, fere. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4_sem_efeito", timeoutTicks = 300)
	public void oGolpeSemEfeitoNaImunidade(GameTestHelper ajudante) {
		limpar(ajudante);
		noite(ajudante);
		chao(ajudante, -2, -2, 4, 9);
		ServerPlayer jogador = jogadorEm(ajudante, new BlockPos(1, 1, 1), 0.0F);
		CriaturaDoVirus c = cacando(ajudante, new BlockPos(1, 1, 6), 4104L, jogador);
		limpar(ajudante, c);
		var danos = ajudante.getLevel().damageSources();
		c.hurt(danos.playerAttack(jogador), 39.0F);
		c.encurtarFase(1);
		ajudante.startSequence()
				.thenWaitUntil(() -> ajudante.assertTrue(c.fase().andando(), "não levantou: " + c.fase()))
				.thenExecute(() -> {
					ajudante.assertTrue(c.caca().imune(Caca.Classe.DANO), "sem a imunidade do dano");
					float antes = c.getHealth();
					c.invulnerableTime = 0;
					ajudante.assertFalse(c.hurt(danos.playerAttack(jogador), 8.0F), "a espada na imunidade feriu");
					ajudante.assertTrue(c.getHealth() == antes, "a vida baixou na imunidade: " + c.getHealth());
					ajudante.assertTrue(c.hurtTime == 0, "o tranco vermelho tocou na imunidade");
					ajudante.assertTrue(c.hurt(danos.onFire(), 1.0F), "o fogo (outra classe) não feriu na imunidade do dano");
					ajudante.assertTrue(c.fase() == Fase.FUGINDO, "o fogo não a fez fugir: " + c.fase());
					fim(ajudante, jogador, c);
				})
				.thenSucceed();
	}

	// ---------------------------------------------------------------- as metas (M-G1 a M-G4)

	/**
	 * M-G1: recua do facho e flanqueia. O jogador parado, de frente para ela, com a tocha na mão: ela recua (a marca RECUANDO) e, em ≤ 300
	 * tiques (15 s), fica nas costas dele (≥ 100° do olhar, a ≤ 8 blocos) ou o acerta.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4_facho", timeoutTicks = 320)
	public void recuaDoFachoEFlanqueia(GameTestHelper ajudante) {
		limpar(ajudante);
		noite(ajudante);
		chao(ajudante, -8, -8, 16, 16);
		ServerPlayer jogador = jogadorEm(ajudante, new BlockPos(4, 1, 4), 0.0F);
		jogador.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.TORCH));
		CriaturaDoVirus c = cacando(ajudante, new BlockPos(4, 1, 9), sementeDoJeito(JeitoDaCaca.BARULHENTA, JeitoDaCaca.SILENCIOSA), jogador);
		limpar(ajudante, c);
		ajudante.assertTrue(Percepcao.temLuzNaMao(jogador), "a tocha na mão não conta como luz");
		AtomicBoolean recuou = new AtomicBoolean();
		AtomicBoolean costas = new AtomicBoolean();
		float vida = jogador.getHealth();
		ajudante.onEachTick(() -> {
			por(ajudante, jogador, new BlockPos(4, 1, 4), 0.0F);
			if (Marcas.tem(c.marcas(), Marcas.RECUANDO)) {
				recuou.set(true);
			}
			if (Percepcao.anguloNoChao(jogador, c.position()) >= 100.0 && c.distanceTo(jogador) <= 8.0) {
				costas.set(true);
			}
		});
		ajudante.succeedWhen(() -> {
			ajudante.assertTrue(recuou.get(), "não recuou do facho");
			ajudante.assertTrue(costas.get() || jogador.getHealth() < vida, "não chegou às costas nem o acertou");
			fim(ajudante, jogador, c);
		});
	}

	/**
	 * M-G2: o bote desarma o escudo: o aviso (12 a 20 tiques) antes do bote, e o golpe do bote no escudo erguido o põe 100 tiques fora. O
	 * PRIMEIRO bote desarma, e vai em linha reta, no alvo e na velocidade do bote, mesmo com a sonda do abrigo A CADA TIQUE (o
	 * {@code createPath}, que na navegação da aranha guarda o bloco do alvo e reapontava o controle de movimento: no 11º expresso, 20/11/2026,
	 * o bote parou no lugar a menos de 3 blocos, e o golpe comum, que não desarma, seguiu até o fim do tempo). O jogador de teste não tica:
	 * não anda nem cai (o recuo do golpe só muda a velocidade dele), e a caça nunca o lê como quem foge.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4_escudo", timeoutTicks = 500)
	public void oBoteDesarmaOEscudo(GameTestHelper ajudante) {
		limpar(ajudante);
		noite(ajudante);
		chao(ajudante, -2, -2, 6, 11);
		AtomicBoolean erguido = new AtomicBoolean(true);
		ServerPlayer jogador = jogadorDeEscudo(ajudante, erguido);
		por(ajudante, jogador, new BlockPos(2, 1, 2), 0.0F);
		jogador.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SHIELD));
		jogador.startUsingItem(InteractionHand.MAIN_HAND);
		CriaturaDoVirus c = GameTestsV0.criatura(ajudante, new BlockPos(2, 1, 8), sementeDoJeito(JeitoDaCaca.BARULHENTA, JeitoDaCaca.SILENCIOSA));
		limpar(ajudante, c);
		// parada até o jogador sair da invulnerabilidade do nascer (60 tiques): antes, o golpe nem chega ao escudo
		c.setNoAi(true);
		AtomicBoolean ligada = new AtomicBoolean(false);
		AtomicLong boteVisto = new AtomicLong(-1L);
		AtomicInteger botes = new AtomicInteger();
		AtomicInteger conferidos = new AtomicInteger();
		// depois do tique dela (o GameTest roda depois do mundo): o que ela fez neste tique, e a sonda para o próximo
		ajudante.onEachTick(() -> {
			if (!ligada.get() || c.isRemoved()) {
				return;
			}
			Caca caca = c.caca();
			ajudante.assertFalse(caca.alvoFoge(), "o jogador parado lido como quem foge");
			long bote = caca.ultimoBote();
			if (bote != boteVisto.get()) {
				boteVisto.set(bote);
				botes.incrementAndGet();
			}
			if (caca.emBote() && ajudante.getLevel().getGameTime() > bote) {
				// um tique inteiro de bote já rodou: o controle de movimento é o do bote, não o da navegação
				double esperado = caca.modificador(caca.numeros().bote());
				double visto = c.getMoveControl().getSpeedModifier();
				ajudante.assertTrue(Math.abs(visto - esperado) < 1.0E-9, "o bote na velocidade da navegação: " + visto + " (a do bote, " + esperado + ")");
				ajudante.assertTrue(Math.abs(c.getMoveControl().getWantedX() - jogador.getX()) < 1.0E-6
						&& Math.abs(c.getMoveControl().getWantedZ() - jogador.getZ()) < 1.0E-6,
						"o bote apontado para outro lugar: " + c.getMoveControl().getWantedX() + ", " + c.getMoveControl().getWantedZ());
				conferidos.incrementAndGet();
			}
			// a sonda do abrigo no pior caso: a cada tique (no jogo, o RoerOAbrigo.canUse a cada 20)
			c.getNavigation().createPath(jogador, 0);
		});
		ajudante.startSequence()
				.thenIdle(65)
				.thenExecute(() -> {
					ajudante.assertTrue(jogador.isBlocking(), "o escudo não está erguido");
					c.setNoAi(false);
					c.setTarget(jogador);
					c.ordenar(Ordem.CACAR);
					ligada.set(true);
				})
				.thenWaitUntil(() -> {
					por(ajudante, jogador, new BlockPos(2, 1, 2), 0.0F);
					ajudante.assertTrue(jogador.getCooldowns().isOnCooldown(Items.SHIELD), String.format(Locale.ROOT,
							"o escudo ainda não foi desarmado (%d botes; o último aviso %d, o último bote %d; ela a %.1f blocos, na %s)", botes.get(),
							c.caca().ultimoAviso(), c.caca().ultimoBote(), c.distanceTo(jogador), c.fase()));
				})
				.thenExecute(() -> {
					long aviso = c.caca().ultimoAviso();
					long bote = c.caca().ultimoBote();
					ajudante.assertTrue(aviso >= 0 && bote >= aviso, "o bote sem o aviso: aviso " + aviso + ", bote " + bote);
					ajudante.assertTrue(bote - aviso >= 6 && bote - aviso <= 20, "o aviso de 0,6 a 1,0 s antes do bote: " + (bote - aviso));
					ajudante.assertTrue(botes.get() == 1, "o escudo só caiu no " + botes.get() + "º bote: o 1º não o desarmou");
					ajudante.assertTrue(conferidos.get() >= 1, "nenhum tique do bote conferido");
					ajudante.assertFalse(jogador.isUsingItem(), "o escudo desarmado e ainda erguido");
					ligada.set(false);
					fim(ajudante, jogador, c);
				})
				.thenSucceed();
	}

	/** M-G3: o golpe com e sem a armadura de ferro: sem, de 3 a 6 (no Normal); com, menos; cada peça gasta 3 × o que o golpe do jogo gasta. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4_golpe", timeoutTicks = 200)
	public void oGolpeComESemArmaduraDeFerro(GameTestHelper ajudante) {
		limpar(ajudante);
		noite(ajudante);
		ServerPlayer jogador = jogadorEm(ajudante, new BlockPos(1, 1, 1), 0.0F);
		CriaturaDoVirus c = GameTestsV0.criatura(ajudante, new BlockPos(1, 1, 3), 4105L);
		limpar(ajudante, c);
		c.setNoAi(true);
		float golpe = (float) c.getAttributeValue(Attributes.ATTACK_DAMAGE);
		ajudante.assertTrue(golpe >= 3.0F && golpe <= 6.0F, "o golpe da semente de 3 a 6: " + golpe);
		float[] perdas = new float[2];
		ajudante.startSequence()
				.thenIdle(65)
				.thenExecute(() -> {
					float antes = jogador.getHealth();
					c.doHurtTarget(jogador);
					perdas[0] = antes - jogador.getHealth();
					ajudante.assertTrue(perdas[0] >= 3.0F - 1.0E-3F && perdas[0] <= 6.0F + 1.0E-3F, "sem armadura, de 3 a 6: " + perdas[0]);
					vestir(jogador, EquipmentSlot.HEAD, Items.IRON_HELMET);
					vestir(jogador, EquipmentSlot.CHEST, Items.IRON_CHESTPLATE);
					vestir(jogador, EquipmentSlot.LEGS, Items.IRON_LEGGINGS);
					vestir(jogador, EquipmentSlot.FEET, Items.IRON_BOOTS);
					ajudante.assertTrue(jogador.getArmorValue() == 15, "a armadura de ferro inteira não conta 15: " + jogador.getArmorValue());
					jogador.setHealth(jogador.getMaxHealth());
				})
				.thenIdle(25)
				.thenExecute(() -> {
					float antes = jogador.getHealth();
					c.doHurtTarget(jogador);
					perdas[1] = antes - jogador.getHealth();
					ajudante.assertTrue(perdas[1] > 0.0F && perdas[1] < perdas[0], "com a armadura de ferro, menos: " + perdas[1] + " contra " + perdas[0]);
					for (EquipmentSlot e : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
						int gasto = jogador.getItemBySlot(e).getDamageValue();
						// o golpe do jogo gasta (int) max(1, dano/4) = 1 por peça com o dano de 3 a 6; o dela, × 3
						ajudante.assertTrue(gasto == CriaturaDoVirus.GASTO_DA_ARMADURA, "a peça " + e + " gastou " + gasto + ", não 3 × 1");
					}
					fim(ajudante, jogador, c);
				})
				.thenSucceed();
	}

	/** M-G4: a velocidade da caça em linha reta, contada em tiques do jogo: de 4,3 a 6,7 blocos/s (a faixa de 5,0 a 5,8 ± 15%). */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4_velocidade", timeoutTicks = 200)
	public void aVelocidadeDaCaca(GameTestHelper ajudante) {
		limpar(ajudante);
		noite(ajudante);
		ServerPlayer jogador = jogadorEm(ajudante, new BlockPos(1, 1, 44), 180.0F);
		CriaturaDoVirus c = cacando(ajudante, new BlockPos(1, 1, 1), sementeDoJeito(JeitoDaCaca.BARULHENTA, JeitoDaCaca.SILENCIOSA), jogador);
		limpar(ajudante, c);
		for (int z = -1; z <= 46; z++) {
			for (int x = -1; x <= 3; x++) {
				ajudante.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
			}
		}
		AtomicReference<Vec3> de = new AtomicReference<>();
		ajudante.startSequence()
				.thenIdle(30)
				.thenExecute(() -> de.set(c.position()))
				.thenIdle(20)
				.thenExecute(() -> {
					Vec3 ate = c.position();
					double dx = ate.x - de.get().x;
					double dz = ate.z - de.get().z;
					double blocosPorSegundo = Math.sqrt(dx * dx + dz * dz);
					ajudante.assertTrue(blocosPorSegundo >= 4.3 && blocosPorSegundo <= 6.7, "a caça a " + blocosPorSegundo + " blocos/s");
					fim(ajudante, jogador, c);
				})
				.thenSucceed();
	}

	// ---------------------------------------------------------------- a percepção (P-G1, P-G2)

	/** P-G1: agachado no escuro a 10 blocos atrás dela, não é achado (60 tiques); com a tocha na mão, é (≤ 20 tiques). */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4_visao", timeoutTicks = 200)
	public void agachadoNoEscuroNaoEhAchadoComATochaEh(GameTestHelper ajudante) {
		limpar(ajudante);
		noite(ajudante);
		// a sala fechada de pedra (o lado de dentro de x 1..3, y 1..3, z 1..15): a luz 0 lá dentro
		for (int x = 0; x <= 4; x++) {
			for (int y = 0; y <= 4; y++) {
				for (int z = 0; z <= 16; z++) {
					boolean dentro = x >= 1 && x <= 3 && y >= 1 && y <= 3 && z >= 1 && z <= 15;
					ajudante.setBlock(new BlockPos(x, y, z), dentro ? Blocks.AIR : Blocks.STONE);
				}
			}
		}
		ServerPlayer jogador = jogadorEm(ajudante, new BlockPos(2, 1, 2), 0.0F);
		jogador.setShiftKeyDown(true);
		// ela a 10 blocos, de costas para ele (olhando para +z), parada no lugar (a velocidade 0: só os sentidos). ⚑ Sem os sentidos até a sala
		// escurecer: o motor de luz leva alguns tiques para tirar a luz do céu da sala recém-fechada, e nesses tiques ele estava na penumbra
		// da meia-noite (a luz 4: agachado, 12 blocos), e ela o achava a 10 (o 3º expresso, 20/11/2026)
		CriaturaDoVirus c = GameTestsV0.criatura(ajudante, new BlockPos(2, 1, 12), 4106L);
		limpar(ajudante, c);
		c.setNoAi(true);
		c.setYRot(0.0F);
		c.setYHeadRot(0.0F);
		c.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.0);
		AtomicLong tocha = new AtomicLong(-1);
		ajudante.startSequence()
				// a luz da sala fechada se apaga em alguns tiques (o motor de luz)
				.thenWaitUntil(() -> ajudante.assertTrue(Percepcao.luzNosOlhos(ajudante.getLevel(), jogador) <= Percepcao.ESCURO_ATE,
						"a sala ainda não está escura: " + Percepcao.luzNosOlhos(ajudante.getLevel(), jogador)))
				.thenExecute(() -> {
					// a sala escura: os sentidos ligam, e ela procura
					ajudante.assertTrue(c.getTarget() == null, "ela já tinha alvo antes de ligar os sentidos");
					c.setNoAi(false);
					c.ordenar(Ordem.PROCURAR);
				})
				.thenExecuteFor(60, () -> {
					por(ajudante, jogador, new BlockPos(2, 1, 2), 0.0F);
					ajudante.assertTrue(c.getTarget() == null, "agachado no escuro a 10 blocos, ela o achou");
					ajudante.assertFalse(Percepcao.ve(c, jogador), "a conta diz que ela o vê");
				})
				.thenExecute(() -> {
					jogador.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.TORCH));
					tocha.set(ajudante.getTick());
				})
				.thenWaitUntil(() -> {
					por(ajudante, jogador, new BlockPos(2, 1, 2), 0.0F);
					boolean achou = c.getTarget() == jogador;
					if (!achou && ajudante.getTick() - tocha.get() > 20) {
						ajudante.fail("com a tocha na mão, ela não o achou em 20 tiques");
					}
					ajudante.assertTrue(achou, "ainda não o achou");
					ajudante.assertTrue(Percepcao.ve(c, jogador), "com a tocha na mão, a conta diz que ela não o vê");
				})
				.thenExecute(() -> fim(ajudante, jogador, c))
				.thenSucceed();
	}

	/**
	 * P-G2: o armário de metal aberto a 14 blocos a atrai (a pista e a PROCURA); a gaveta de madeira a 14, não. E a regra do jogo: o passo
	 * agachado a 5 blocos não se ouve; o passo andando a 10, sim.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4_escuta", timeoutTicks = 100)
	public void oMetalChamaAMadeiraNao(GameTestHelper ajudante) {
		limpar(ajudante);
		noite(ajudante);
		ServerLevel level = ajudante.getLevel();
		// o jogador longe (fora da visão de 64), só a fonte do barulho
		ServerPlayer jogador = jogadorEm(ajudante, new BlockPos(20, 1, 90), 0.0F);
		CriaturaDoVirus metal = GameTestsV0.criatura(ajudante, new BlockPos(0, 1, 0), 4107L);
		CriaturaDoVirus madeira = GameTestsV0.criatura(ajudante, new BlockPos(40, 1, 0), 4108L);
		limpar(ajudante, metal, madeira);
		for (CriaturaDoVirus c : new CriaturaDoVirus[] {metal, madeira}) {
			c.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.0);
		}
		BlockPos armario = new BlockPos(0, 1, 14);
		BlockPos gaveta = new BlockPos(40, 1, 14);
		ajudante.setBlock(armario, Blocks.IRON_BLOCK);
		ajudante.setBlock(gaveta, Blocks.OAK_PLANKS);
		ajudante.startSequence()
				.thenIdle(2)
				.thenExecute(() -> {
					ajudante.assertTrue(metal.fase() == Fase.ESPREITA && madeira.fase() == Fase.ESPREITA, "não começaram rondando");
					level.gameEvent(jogador, GameEvent.CONTAINER_OPEN, Vec3.atCenterOf(ajudante.absolutePos(armario)));
					level.gameEvent(jogador, GameEvent.CONTAINER_OPEN, Vec3.atCenterOf(ajudante.absolutePos(gaveta)));
					ajudante.assertTrue(metal.fase() == Fase.PROCURA, "o metal a 14 não a chamou: " + metal.fase());
					Vec3 pista = metal.caca().pista();
					ajudante.assertTrue(pista != null && pista.distanceTo(Vec3.atCenterOf(ajudante.absolutePos(armario))) < 1.5,
							"a pista não é o armário: " + pista);
					ajudante.assertTrue(madeira.fase() == Fase.ESPREITA, "a madeira a 14 a chamou: " + madeira.fase());
					ajudante.assertTrue(madeira.caca().pista() == null, "a madeira a 14 deixou pista");
					// a regra do jogo: agachado, o passo não vibra
					jogador.setShiftKeyDown(true);
					level.gameEvent(jogador, GameEvent.STEP, Vec3.atCenterOf(ajudante.absolutePos(new BlockPos(40, 1, 5))));
					ajudante.assertTrue(madeira.caca().pista() == null, "o passo agachado a 5 blocos foi ouvido");
					jogador.setShiftKeyDown(false);
					level.gameEvent(jogador, GameEvent.STEP, Vec3.atCenterOf(ajudante.absolutePos(new BlockPos(40, 1, 10))));
					ajudante.assertTrue(madeira.caca().pista() != null && madeira.fase() == Fase.PROCURA, "o passo andando a 10 não foi ouvido");
					fim(ajudante, jogador, metal, madeira);
				})
				.thenSucceed();
	}
}
