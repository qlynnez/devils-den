package com.devilsden.dev.gametest;

import java.util.UUID;

import com.devilsden.criaturas.novas.RegistroDasNovas;
import com.devilsden.criaturas.novas.anjo.AnjoAdormecido;
import com.devilsden.criaturas.novas.anjo.ParametrosDoAnjo;
import com.devilsden.criaturas.novas.comum.ParametrosDasNovas;
import com.devilsden.ruinas.estatuas.EstatuasNoChunk;
import com.devilsden.ruinas.nether.DespawnDaNoite;
import com.devilsden.terra.NoiteDoNether;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.BeforeBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * OS GAMETESTS DO ANJO ADORMECIDO (as criaturas novas, 04/12/2026; a especificação 08, seção 9.2; a frente {@code novo-anjo}). Cada um num
 * lote só dele (o relógio dos testes é global): o anjo no chão de pedra em z 2, o jogador em sobrevivência em z 11, os dois no eixo x 2.
 * Olhando para o −z (o giro 180), o jogador vê o anjo; para o +z (o giro 0), dá as costas.
 * <ol>
 * <li>o tipo registrado, com a vida da tabela (o da base);</li>
 * <li>de dia ele é pedra: não acorda nem se mexe, com o jogador de costas a 9 blocos;</li>
 * <li>à noite, de costas para ele: acorda, pega o alvo e ANDA;</li>
 * <li>olhado, não anda (forçado acordado, o jogador de frente o tempo todo): congelado e no mesmo lugar;</li>
 * <li>congela NA HORA: andando, o jogador se vira; no tique seguinte está congelado, e não sai do lugar;</li>
 * <li>a parede de pedra esconde (ele anda); a de vidro não (o raio VISUAL atravessa o vidro: congelado). Desde 05/12/2026, dentro de uma
 * CAIXA de pedra (o {@link #caixa}): a parede sozinha tinha 5 de largura sobre o chão de 5, e o anjo descia do chão e a contornava pela
 * ponta, à vista do jogador (o 45º expresso e 10 de 30 cópias medidas: congelado com razão, fora da sombra da parede);</li>
 * <li>de 2 jogadores, um de costas e o outro olhando: congelado; quando o 2º se vira, a memória de 6 tiques passa e ele solta;</li>
 * <li>de costas, ele chega e golpeia: a vida do jogador cai;</li>
 * <li>(05/12/2026, a crítica, item 6a) ao AMANHECER, o anjo acordado só volta ao sono num tique em que ninguém olha: olhado na virada da
 * hora, segue ACORDADO e congelado; de costas, dorme;</li>
 * <li>(05/12/2026, a crítica, item 6b) a LUZ NÃO AFASTA o anjo: o chão de pedra luminosa e as tochas no caminho, o jogador de costas, e ele
 * acorda e anda como no escuro.</li>
 * </ol>
 * O "na hora" do 5: o GameTest vira o jogador no tique 60 e confere no 62 (até 2 tiques: a ordem do tique do teste e o do anjo não é fixa).
 */
public class GameTestsAnjo implements FabricGameTest {
	private static final long NOITE = 18_000L;
	private static final long DIA = 6_000L;
	private static final float DE_FRENTE = 180.0F;
	private static final float DE_COSTAS = 0.0F;

	@GameTest(template = EMPTY_STRUCTURE, batch = "anjo_tipo")
	public void oTipoRegistrado(GameTestHelper ajudante) {
		Mob m = RegistroDasNovas.ANJO.create(ajudante.getLevel());
		ajudante.assertTrue(m != null, "não criou");
		ajudante.assertTrue(Math.abs(m.getMaxHealth() - ParametrosDasNovas.ANJO_VIDA) < 1e-6, "a vida: " + m.getMaxHealth());
		ajudante.succeed();
	}

	// ---------------------------------------------------------------- o palco

	private static void relogio(long t) {
		NoiteDoNether.relogioDosTestes = t;
		DespawnDaNoite.ligado = false;
	}

	private static void semRelogio() {
		NoiteDoNether.relogioDosTestes = null;
		DespawnDaNoite.ligado = true;
	}

	/** O chão de pedra (x 0 a 4, z 0 a 13, y 1) e o ar de 3 em cima. */
	private static void chao(GameTestHelper ajudante) {
		for (int x = 0; x <= 4; x++) {
			for (int z = 0; z <= 13; z++) {
				ajudante.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
				for (int y = 2; y <= 4; y++) {
					ajudante.setBlock(new BlockPos(x, y, z), Blocks.AIR);
				}
			}
		}
	}

	/** A parede (x 0 a 4, y 2 a 5) em z 7. */
	private static void parede(GameTestHelper ajudante, Block bloco) {
		for (int x = 0; x <= 4; x++) {
			for (int y = 2; y <= 5; y++) {
				ajudante.setBlock(new BlockPos(x, y, 7), bloco);
			}
		}
	}

	/**
	 * A caixa do 6 (05/12/2026): as paredes de pedra dos lados (x 0 e x 4) e das pontas (z 0 e z 13), y 2 a 5, em volta do chão. O vão de
	 * dentro (x 1 a 3) é todo coberto pela parede de z 7: o anjo não tem por onde sair do chão nem contornar a parede. Sem a caixa, ele descia
	 * do chão (o mundo plano fica 2 abaixo) e aparecia ao lado da ponta da parede, em (−0,58; 7,21) relativos, à vista: o olhar estava certo.
	 */
	private static void caixa(GameTestHelper ajudante) {
		for (int y = 2; y <= 5; y++) {
			for (int z = 0; z <= 13; z++) {
				ajudante.setBlock(new BlockPos(0, y, z), Blocks.STONE);
				ajudante.setBlock(new BlockPos(4, y, z), Blocks.STONE);
			}
			for (int x = 1; x <= 3; x++) {
				ajudante.setBlock(new BlockPos(x, y, 0), Blocks.STONE);
				ajudante.setBlock(new BlockPos(x, y, 13), Blocks.STONE);
			}
		}
	}

	/** Onde o anjo está, relativo ao teste (a mensagem das falhas). */
	private static String onde(GameTestHelper ajudante, AnjoAdormecido a) {
		BlockPos o = ajudante.absolutePos(BlockPos.ZERO);
		return String.format(java.util.Locale.ROOT, "o anjo em (%.2f; %.2f; %.2f) relativos, %s", a.getX() - o.getX(), a.getY() - o.getY(),
				a.getZ() - o.getZ(), a.estadoDoComando());
	}

	private static AnjoAdormecido anjo(GameTestHelper ajudante, long semente) {
		return (AnjoAdormecido) GameTestsNovasBase.estatua(ajudante, EstatuasNoChunk.Tipo.ANJO, new BlockPos(2, 2, 2),
				new UUID(semente, 0x8000000000000000L | semente));
	}

	private static ServerPlayer jogador(GameTestHelper ajudante, int z, float giro) {
		ServerPlayer j = GameTestsV0.jogadorEmSobrevivencia(ajudante);
		BlockPos p = ajudante.absolutePos(new BlockPos(2, 2, z));
		j.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, giro, 0.0F);
		virar(j, giro);
		return j;
	}

	private static void virar(ServerPlayer j, float giro) {
		j.setYRot(giro);
		j.setYHeadRot(giro);
		j.setXRot(0.0F);
	}

	// ---------------------------------------------------------------- 2

	@BeforeBatch(batch = "anjo_dia")
	public void antesDia(ServerLevel l) {
		relogio(DIA);
	}

	@AfterBatch(batch = "anjo_dia")
	public void depoisDia(ServerLevel l) {
		semRelogio();
	}

	/** 2: de dia ele é pedra. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "anjo_dia", timeoutTicks = 100)
	public void oAnjoDeDiaNaoSeMexe(GameTestHelper ajudante) {
		chao(ajudante);
		AnjoAdormecido a = anjo(ajudante, 21L);
		ServerPlayer j = jogador(ajudante, 11, DE_COSTAS);
		double x = a.getX();
		double z = a.getZ();
		GameTestsV0.aoFim(ajudante, 100, a, j);
		ajudante.runAfterDelay(60, () -> {
			ajudante.assertTrue(a.estado() == AnjoAdormecido.Estado.DORMENTE, "acordou de dia: " + a.estadoDoComando());
			ajudante.assertTrue(Math.abs(a.getX() - x) < 0.01 && Math.abs(a.getZ() - z) < 0.01, "andou de dia");
			GameTestsV0.tirar(ajudante, a, j);
			ajudante.succeed();
		});
	}

	// ---------------------------------------------------------------- 3

	@BeforeBatch(batch = "anjo_anda")
	public void antesAnda(ServerLevel l) {
		relogio(NOITE);
	}

	@AfterBatch(batch = "anjo_anda")
	public void depoisAnda(ServerLevel l) {
		semRelogio();
	}

	/** 3: à noite, de costas para ele, ele acorda e anda. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "anjo_anda", timeoutTicks = 140)
	public void oAnjoNaoOlhadoAnda(GameTestHelper ajudante) {
		chao(ajudante);
		AnjoAdormecido a = anjo(ajudante, 31L);
		ServerPlayer j = jogador(ajudante, 11, DE_COSTAS);
		double z = a.getZ();
		GameTestsV0.aoFim(ajudante, 140, a, j);
		ajudante.runAfterDelay(100, () -> {
			ajudante.assertTrue(a.estado() == AnjoAdormecido.Estado.ACORDADO, "não acordou: " + a.estadoDoComando());
			ajudante.assertTrue(a.getTarget() == j, "sem o alvo");
			ajudante.assertTrue(a.getZ() - z >= 1.5, "não andou: " + (a.getZ() - z));
			GameTestsV0.tirar(ajudante, a, j);
			ajudante.succeed();
		});
	}

	// ---------------------------------------------------------------- 4

	@BeforeBatch(batch = "anjo_olhado")
	public void antesOlhado(ServerLevel l) {
		relogio(NOITE);
	}

	@AfterBatch(batch = "anjo_olhado")
	public void depoisOlhado(ServerLevel l) {
		semRelogio();
	}

	/** 4: olhado o tempo todo, ele não anda. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "anjo_olhado", timeoutTicks = 120)
	public void oAnjoOlhadoNaoAnda(GameTestHelper ajudante) {
		chao(ajudante);
		AnjoAdormecido a = anjo(ajudante, 41L);
		ServerPlayer j = jogador(ajudante, 11, DE_FRENTE);
		a.forcarAcordada(true);
		double x = a.getX();
		double z = a.getZ();
		GameTestsV0.aoFim(ajudante, 120, a, j);
		ajudante.runAfterDelay(80, () -> {
			ajudante.assertTrue(a.estado() == AnjoAdormecido.Estado.ACORDADO && a.congelado(), "não congelou: " + a.estadoDoComando());
			ajudante.assertTrue(Math.abs(a.getX() - x) < 0.01 && Math.abs(a.getZ() - z) < 0.01, "andou olhado: " + (a.getZ() - z));
			GameTestsV0.tirar(ajudante, a, j);
			ajudante.succeed();
		});
	}

	// ---------------------------------------------------------------- 5

	@BeforeBatch(batch = "anjo_na_hora")
	public void antesNaHora(ServerLevel l) {
		relogio(NOITE);
	}

	@AfterBatch(batch = "anjo_na_hora")
	public void depoisNaHora(ServerLevel l) {
		semRelogio();
	}

	/** 5: andando, o jogador se vira: congelado no tique seguinte, e não sai do lugar. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "anjo_na_hora", timeoutTicks = 160)
	public void oAnjoCongelaNaHora(GameTestHelper ajudante) {
		chao(ajudante);
		AnjoAdormecido a = anjo(ajudante, 51L);
		ServerPlayer j = jogador(ajudante, 12, DE_COSTAS);
		a.forcarAcordada(true);
		double z0 = a.getZ();
		double[] preso = new double[2];
		GameTestsV0.aoFim(ajudante, 160, a, j);
		ajudante.runAfterDelay(60, () -> {
			ajudante.assertTrue(!a.congelado() && a.getZ() - z0 >= 0.5, "não andava antes de olhado: " + (a.getZ() - z0));
			virar(j, DE_FRENTE);
		});
		ajudante.runAfterDelay(62, () -> {
			ajudante.assertTrue(a.congelado(), "não congelou na hora");
			preso[0] = a.getX();
			preso[1] = a.getZ();
		});
		ajudante.runAfterDelay(100, () -> {
			ajudante.assertTrue(a.congelado(), "soltou olhado");
			ajudante.assertTrue(Math.abs(a.getX() - preso[0]) < 0.05 && Math.abs(a.getZ() - preso[1]) < 0.05,
					"andou congelado: " + (a.getZ() - preso[1]));
			GameTestsV0.tirar(ajudante, a, j);
			ajudante.succeed();
		});
	}

	// ---------------------------------------------------------------- 6

	@BeforeBatch(batch = "anjo_parede")
	public void antesParede(ServerLevel l) {
		relogio(NOITE);
	}

	@AfterBatch(batch = "anjo_parede")
	public void depoisParede(ServerLevel l) {
		semRelogio();
	}

	/**
	 * 6: a parede de pedra esconde o anjo do jogador (ele anda até ela); a de vidro, não. Na caixa ({@link #caixa}): o anjo só chega à
	 * parede de z 7, nunca ao lado dela.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "anjo_parede", timeoutTicks = 120)
	public void aParedeEscondeOVidroNao(GameTestHelper ajudante) {
		chao(ajudante);
		caixa(ajudante);
		parede(ajudante, Blocks.STONE);
		AnjoAdormecido a = anjo(ajudante, 61L);
		ServerPlayer j = jogador(ajudante, 11, DE_FRENTE);
		a.forcarAcordada(true);
		double z0 = a.getZ();
		GameTestsV0.aoFim(ajudante, 120, a, j);
		ajudante.runAfterDelay(40, () -> {
			ajudante.assertTrue(!a.congelado(), "congelou atrás da pedra: " + onde(ajudante, a));
			ajudante.assertTrue(a.getZ() - z0 >= 1.5, "não andou atrás da pedra: " + onde(ajudante, a));
			parede(ajudante, Blocks.GLASS);
		});
		ajudante.runAfterDelay(60, () -> {
			ajudante.assertTrue(a.congelado(), "não congelou atrás do vidro: " + onde(ajudante, a));
			GameTestsV0.tirar(ajudante, a, j);
			ajudante.succeed();
		});
	}

	// ---------------------------------------------------------------- 7

	@BeforeBatch(batch = "anjo_dois")
	public void antesDois(ServerLevel l) {
		relogio(NOITE);
	}

	@AfterBatch(batch = "anjo_dois")
	public void depoisDois(ServerLevel l) {
		semRelogio();
	}

	/** 7: basta um olhar; quando ele se vira, a memória de 6 tiques passa e o anjo solta. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "anjo_dois", timeoutTicks = 120)
	public void umOlhaOOutroNao(GameTestHelper ajudante) {
		chao(ajudante);
		AnjoAdormecido a = anjo(ajudante, 71L);
		ServerPlayer costas = jogador(ajudante, 11, DE_COSTAS);
		ServerPlayer olha = jogador(ajudante, 13, DE_FRENTE);
		a.forcarAcordada(true);
		GameTestsV0.aoFim(ajudante, 120, a, costas, olha);
		ajudante.runAfterDelay(30, () -> {
			ajudante.assertTrue(a.congelado(), "um olhando e ele não congelou");
			virar(olha, DE_COSTAS);
		});
		ajudante.runAfterDelay(30 + 2 + 6 + 4, () -> {
			ajudante.assertTrue(!a.congelado(), "ninguém olha e ele segue congelado");
			GameTestsV0.tirar(ajudante, a, costas, olha);
			ajudante.succeed();
		});
	}

	// ---------------------------------------------------------------- 8

	@BeforeBatch(batch = "anjo_golpe")
	public void antesGolpe(ServerLevel l) {
		relogio(NOITE);
	}

	@AfterBatch(batch = "anjo_golpe")
	public void depoisGolpe(ServerLevel l) {
		semRelogio();
	}

	/** 8: de costas, ele chega e golpeia. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "anjo_golpe", timeoutTicks = 200)
	public void oAnjoAtacaDeCostas(GameTestHelper ajudante) {
		chao(ajudante);
		AnjoAdormecido a = anjo(ajudante, 81L);
		ServerPlayer j = jogador(ajudante, 6, DE_COSTAS);
		a.forcarAcordada(true);
		float vida = j.getHealth();
		GameTestsV0.aoFim(ajudante, 200, a, j);
		ajudante.runAfterDelay(160, () -> {
			ajudante.assertTrue(j.getHealth() < vida, "não golpeou: a vida " + j.getHealth() + ", o anjo a " + a.distanceTo(j));
			GameTestsV0.tirar(ajudante, a, j);
			ajudante.succeed();
		});
	}

	// ---------------------------------------------------------------- 9

	@BeforeBatch(batch = "anjo_amanhecer")
	public void antesAmanhecer(ServerLevel l) {
		relogio(NOITE);
	}

	@AfterBatch(batch = "anjo_amanhecer")
	public void depoisAmanhecer(ServerLevel l) {
		semRelogio();
	}

	/** 9: ao amanhecer, olhado, ele segue acordado (e preso); só dorme quando ninguém olha. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "anjo_amanhecer", timeoutTicks = 140)
	public void aoAmanhecerSoDormeSemOlhar(GameTestHelper ajudante) {
		chao(ajudante);
		AnjoAdormecido a = anjo(ajudante, 91L);
		ServerPlayer j = jogador(ajudante, 13, DE_COSTAS);
		GameTestsV0.aoFim(ajudante, 140, a, j);
		ajudante.runAfterDelay(4, () -> {
			ajudante.assertTrue(a.estado() == AnjoAdormecido.Estado.ACORDADO, "não acordou de noite: " + a.estadoDoComando());
			virar(j, DE_FRENTE);
		});
		ajudante.runAfterDelay(14, () -> {
			ajudante.assertTrue(a.congelado(), "olhado e não congelou: " + a.estadoDoComando());
			// o amanhecer: a hora vira com o jogador olhando
			NoiteDoNether.relogioDosTestes = DIA;
		});
		ajudante.runAfterDelay(60, () -> {
			ajudante.assertTrue(a.estado() == AnjoAdormecido.Estado.ACORDADO && a.congelado(),
					"mudou de pose olhado (o amanhecer): " + a.estadoDoComando());
			virar(j, DE_COSTAS);
		});
		ajudante.runAfterDelay(60 + 2 * ParametrosDoAnjo.TROCA_A_CADA + 6, () -> {
			ajudante.assertTrue(a.estado() == AnjoAdormecido.Estado.DORMENTE, "de costas ao amanhecer e não dormiu: " + a.estadoDoComando());
			GameTestsV0.tirar(ajudante, a, j);
			ajudante.succeed();
		});
	}

	// ---------------------------------------------------------------- 10

	@BeforeBatch(batch = "anjo_luz")
	public void antesLuz(ServerLevel l) {
		relogio(NOITE);
	}

	@AfterBatch(batch = "anjo_luz")
	public void depoisLuz(ServerLevel l) {
		semRelogio();
	}

	/** 10: a luz não afasta o anjo: o caminho de pedra luminosa (a luz 15) com tochas dos 2 lados, o jogador de costas; ele anda igual ao 3. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "anjo_luz", timeoutTicks = 140)
	public void aLuzNaoAfastaOAnjo(GameTestHelper ajudante) {
		chao(ajudante);
		for (int z = 0; z <= 13; z++) {
			ajudante.setBlock(new BlockPos(2, 1, z), Blocks.GLOWSTONE);
			if (z % 3 == 1) {
				ajudante.setBlock(new BlockPos(0, 2, z), Blocks.TORCH);
				ajudante.setBlock(new BlockPos(4, 2, z), Blocks.TORCH);
			}
		}
		AnjoAdormecido a = anjo(ajudante, 101L);
		ServerPlayer j = jogador(ajudante, 11, DE_COSTAS);
		double z = a.getZ();
		GameTestsV0.aoFim(ajudante, 140, a, j);
		ajudante.runAfterDelay(100, () -> {
			int luz = ajudante.getLevel().getMaxLocalRawBrightness(a.blockPosition());
			ajudante.assertTrue(luz >= 13, "o caminho não está claro: a luz " + luz);
			ajudante.assertTrue(a.estado() == AnjoAdormecido.Estado.ACORDADO, "não acordou na luz: " + a.estadoDoComando());
			ajudante.assertTrue(a.getTarget() == j, "sem o alvo na luz");
			ajudante.assertTrue(a.getZ() - z >= 1.5, "a luz o afastou: andou " + (a.getZ() - z));
			GameTestsV0.tirar(ajudante, a, j);
			ajudante.succeed();
		});
	}
}
