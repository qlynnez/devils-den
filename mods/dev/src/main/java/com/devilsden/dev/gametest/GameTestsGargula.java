package com.devilsden.dev.gametest;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import com.devilsden.criaturas.novas.RegistroDasNovas;
import com.devilsden.criaturas.novas.comum.ParametrosDasNovas;
import com.devilsden.criaturas.novas.gargula.Gargula;
import com.devilsden.criaturas.novas.gargula.ParametrosDaGargula;
import com.devilsden.dev.DevilsDenDev;
import com.devilsden.ruinas.estatuas.EstatuasNoChunk;
import com.devilsden.terra.NoiteDoNether;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.BeforeBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/**
 * OS GAMETESTS DA GÁRGULA (as criaturas novas, 04/12/2026; a especificação 08, seção 9.2, com as correções A7 e B9). A base escreveu o 1º (o
 * tipo registrado); a frente {@code novo-gargula} acrescentou os do comportamento, cada um num lote só dele, com o relógio forçado
 * ({@code NoiteDoNether.relogioDosTestes}) e a bolha do início desligada ({@code Gargula.bolhaDosTestes = false}: o mundo dos testes não é do
 * tipo do ermo), o jogador de teste em sobrevivência ({@code GameTestsV0.jogadorEmSobrevivencia}):
 * <ol>
 * <li>{@code aGargulaDePedraNaoSeMexeNemApanha}: às 6.000, o golpe da espada não tira vida, e a posição e o giro ficam por 200 tiques;</li>
 * <li>{@code aGargulaAcordaANoite}: às 13.000, sai da pedra e fica ACORDADA em até 80 tiques;</li>
 * <li>{@code aGargulaPlanaEAtaca}: o poleiro a 10 de altura, o jogador a 12 no chão: a vida dele cai em até 400 tiques;</li>
 * <li>{@code aGargulaDesceEmEspiral} (a A7): o poleiro a 40, o jogador a 8: a vida dele cai em até 600 tiques;</li>
 * <li>{@code aGargulaVoltaAoPoleiroEPetrifica}: de 22.700 a 24.100 (um tique de relógio por tique), solta longe do poleiro: no fim, no
 * poleiro com ±0,5 e de PEDRA;</li>
 * <li>{@code oPoleiroQuebradoPetrificaNoChao}: o poleiro quebrado; no fim, de PEDRA, com o {@code onGround} e sem o {@code noGravity};</li>
 * <li>{@code aLuzAfastaAGargula}: a luz de bloco 15 nos olhos do jogador: nenhum golpe em 400 tiques;</li>
 * <li>{@code naBolhaElaNaoAcorda}: às 13.000 dentro da bolha: de PEDRA por 120 tiques;</li>
 * <li>desde a crítica de 04/12/2026: {@code oFachoFazAGargulaRecuar} e {@code aLuzQueAcendeFazAGargulaRecuar} (a que já caça recua 3 ou mais
 * no plano em 100 tiques e não golpeia mais), {@code aQuartaGargulaNaoEscolheOJogador} (o teto de 3 por jogador),
 * {@code oPoleiroAcesoElaPousaNaBordaEscura} (3.6) e, no {@code aGargulaDesceEmEspiral}, o ângulo: a descida real a cada tique, acima do
 * chão da espiral, a 70° ou menos;</li>
 * <li>{@code aMedidaDasEstatuasDePedra} (a seção 10): 40 de pedra de dia, o tique de todas medido 200 vezes; a régua: ≤ 0,5 ms por tique.</li>
 * </ol>
 */
public class GameTestsGargula implements FabricGameTest {
	@GameTest(template = EMPTY_STRUCTURE, batch = "gargula_tipo")
	public void oTipoRegistrado(GameTestHelper ajudante) {
		Mob m = RegistroDasNovas.GARGULA.create(ajudante.getLevel());
		ajudante.assertTrue(m != null, "não criou");
		ajudante.assertTrue(Math.abs(m.getMaxHealth() - ParametrosDasNovas.GARGULA_VIDA) < 1e-6, "a vida: " + m.getMaxHealth());
		ajudante.succeed();
	}

	// ---------------------------------------------------------------- os ajudantes

	static void relogio(long t) {
		NoiteDoNether.relogioDosTestes = t;
		Gargula.bolhaDosTestes = Boolean.FALSE;
	}

	static void soltar() {
		NoiteDoNether.relogioDosTestes = null;
		Gargula.bolhaDosTestes = null;
	}

	/** Os blocos que o teste pôs (absolutos), para tirar no fim: o que passa da estrutura vazia não é limpo pelo jogo. */
	static final class Obra {
		final GameTestHelper ajudante;
		final List<BlockPos> postos = new ArrayList<>();

		Obra(GameTestHelper ajudante) {
			this.ajudante = ajudante;
		}

		void por(int x, int y, int z, Block b) {
			BlockPos p = this.ajudante.absolutePos(new BlockPos(x, y, z));
			this.ajudante.getLevel().setBlockAndUpdate(p, b.defaultBlockState());
			this.postos.add(p);
		}

		void chao(int x0, int z0, int x1, int z1) {
			for (int x = x0; x <= x1; x++) {
				for (int z = z0; z <= z1; z++) {
					this.por(x, 1, z, Blocks.STONE);
				}
			}
		}

		void pilar(int x, int z, int topo) {
			for (int y = 1; y <= topo; y++) {
				this.por(x, y, z, Blocks.STONE);
			}
		}

		void tirar() {
			ServerLevel l = this.ajudante.getLevel();
			for (BlockPos p : this.postos) {
				l.setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
			}
		}
	}

	static Gargula gargula(GameTestHelper ajudante, int x, int y, int z, UUID u) {
		return (Gargula) GameTestsNovasBase.estatua(ajudante, EstatuasNoChunk.Tipo.GARGULA, new BlockPos(x, y, z), u);
	}

	static ServerPlayer jogador(GameTestHelper ajudante, double x, double y, double z) {
		ServerPlayer j = GameTestsV0.jogadorEmSobrevivencia(ajudante);
		BlockPos p = ajudante.absolutePos(BlockPos.ZERO);
		j.moveTo(p.getX() + x, p.getY() + y, p.getZ() + z, 0.0F, 0.0F);
		j.setHealth(j.getMaxHealth());
		return j;
	}

	// ---------------------------------------------------------------- 1: a pedra

	@BeforeBatch(batch = "gargula_pedra")
	public void antesPedra(ServerLevel l) {
		relogio(6_000L);
	}

	@AfterBatch(batch = "gargula_pedra")
	public void depoisPedra(ServerLevel l) {
		soltar();
	}

	@GameTest(template = EMPTY_STRUCTURE, batch = "gargula_pedra", timeoutTicks = 260)
	public void aGargulaDePedraNaoSeMexeNemApanha(GameTestHelper ajudante) {
		Obra o = new Obra(ajudante);
		o.chao(1, 1, 5, 5);
		Gargula g = gargula(ajudante, 3, 2, 3, new UUID(0x6A4L, 0x8000000000000101L));
		ServerPlayer j = jogador(ajudante, 3.5, 2, 5.0);
		j.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
		GameTestsV0.aoFim(ajudante, 260, g, j);
		ajudante.runAfterDelay(5, () -> {
			double x = g.getX(), y = g.getY(), z = g.getZ();
			float giro = g.getYRot();
			float vida = g.getHealth();
			j.attack(g);
			ajudante.runAfterDelay(200, () -> {
				ajudante.assertTrue(g.getHealth() == vida, "a pedra apanhou: " + vida + " -> " + g.getHealth());
				ajudante.assertTrue(g.estado() == Gargula.Estado.PEDRA, "o estado: " + g.estado());
				ajudante.assertTrue(Math.abs(g.getX() - x) < 1e-3 && Math.abs(g.getY() - y) < 1e-3 && Math.abs(g.getZ() - z) < 1e-3,
						"a pedra se mexeu");
				ajudante.assertTrue(Math.abs(g.getYRot() - giro) <= 0.5F, "o giro: " + giro + " -> " + g.getYRot());
				GameTestsV0.tirar(ajudante, g, j);
				o.tirar();
				ajudante.succeed();
			});
		});
	}

	// ---------------------------------------------------------------- 2: o acordar

	@BeforeBatch(batch = "gargula_acorda")
	public void antesAcorda(ServerLevel l) {
		relogio(13_000L);
	}

	@AfterBatch(batch = "gargula_acorda")
	public void depoisAcorda(ServerLevel l) {
		soltar();
	}

	@GameTest(template = EMPTY_STRUCTURE, batch = "gargula_acorda", timeoutTicks = 120)
	public void aGargulaAcordaANoite(GameTestHelper ajudante) {
		Obra o = new Obra(ajudante);
		o.chao(1, 1, 5, 5);
		Gargula g = gargula(ajudante, 3, 2, 3, new UUID(0x6A5L, 0x8000000000000102L));
		GameTestsV0.aoFim(ajudante, 120, g);
		ajudante.runAfterDelay(80, () -> {
			ajudante.assertTrue(g.estado() == Gargula.Estado.ACORDADA, "o estado às 13.000: " + g.estado());
			GameTestsV0.tirar(ajudante, g);
			o.tirar();
			ajudante.succeed();
		});
	}

	// ---------------------------------------------------------------- 3 e 4: o planar e o golpe

	@BeforeBatch(batch = "gargula_plana")
	public void antesPlana(ServerLevel l) {
		relogio(13_000L);
	}

	@AfterBatch(batch = "gargula_plana")
	public void depoisPlana(ServerLevel l) {
		soltar();
	}

	@GameTest(template = EMPTY_STRUCTURE, batch = "gargula_plana", timeoutTicks = 420)
	public void aGargulaPlanaEAtaca(GameTestHelper ajudante) {
		planaEAtaca(ajudante, 10, 12, 420, new UUID(0x6A6L, 0x8000000000000103L));
	}

	@BeforeBatch(batch = "gargula_espiral")
	public void antesEspiral(ServerLevel l) {
		relogio(13_000L);
	}

	@AfterBatch(batch = "gargula_espiral")
	public void depoisEspiral(ServerLevel l) {
		soltar();
	}

	@GameTest(template = EMPTY_STRUCTURE, batch = "gargula_espiral", timeoutTicks = 620)
	public void aGargulaDesceEmEspiral(GameTestHelper ajudante) {
		planaEAtaca(ajudante, 40, 8, 620, new UUID(0x6A7L, 0x8000000000000104L));
	}

	/** O poleiro (um pilar) a {@code altura}, o jogador no chão a {@code longe} no x: a vida dele cai antes do tempo. */
	static void planaEAtaca(GameTestHelper ajudante, int altura, int longe, int tempo, UUID u) {
		boolean conferirAngulo = altura > longe;
		Obra o = new Obra(ajudante);
		o.chao(1, 1, longe + 4, 4);
		o.pilar(2, 2, altura);
		Gargula g = gargula(ajudante, 2, altura + 1, 2, u);
		ServerPlayer j = jogador(ajudante, 2.5 + longe, 2, 2.5);
		float vida = j.getHealth();
		GameTestsV0.aoFim(ajudante, tempo, g, j);
		long[] golpe = {-1};
		// o ângulo da descida (a correção 6 da crítica, 04/12/2026): a cada tique do voo direto ACIMA do chão da espiral (o alvo + 0,4 +
		// ESPIRAL_ACIMA), o passo real (a posição de um tique ao outro) desce a 70° ou menos
		double[] antes = {Double.NaN, 0, 0};
		double[] angulo = {0.0, 0};
		ajudante.onEachTick(() -> {
			if (golpe[0] < 0 && !Double.isNaN(antes[0]) && g.voandoDireto()
					&& g.getY() > j.getY() + 0.4 + ParametrosDaGargula.ESPIRAL_ACIMA + 0.5) {
				double dh = Math.hypot(g.getX() - antes[0], g.getZ() - antes[2]);
				double dy = antes[1] - g.getY();
				if (dy > 0.05) {
					angulo[0] = Math.max(angulo[0], Math.toDegrees(Math.atan2(dy, dh)));
					angulo[1]++;
				}
			}
			antes[0] = g.getX();
			antes[1] = g.getY();
			antes[2] = g.getZ();
			if (golpe[0] < 0 && j.getHealth() < vida) {
				golpe[0] = ajudante.getTick();
				DevilsDenDev.LOGGER.info("[medida] {}", String.format(Locale.ROOT,
						"gárgula: o poleiro a %d, o jogador a %d: o 1º golpe no tique %d (o acordar leva %d); a descida mais íngreme %.1f° em %d"
								+ " tiques de voo descendo acima de alvo + 4", altura, longe, golpe[0], ParametrosDasNovas.TRANSICAO, angulo[0],
						(int) angulo[1]));
				GameTestsV0.tirar(ajudante, g, j);
				o.tirar();
				if (conferirAngulo) {
					ajudante.assertTrue(angulo[1] >= 10, "poucos tiques de descida medidos: " + (int) angulo[1]);
					ajudante.assertTrue(angulo[0] <= ParametrosDaGargula.DESCIDA_MAXIMA + 0.5, "desceu a " + angulo[0] + "°");
				}
				ajudante.succeed();
			}
		});
		ajudante.runAfterDelay(tempo - 5, () -> {
			if (golpe[0] < 0) {
				String onde = String.format(Locale.ROOT, "%.1f %.1f %.1f %s", g.getX(), g.getY(), g.getZ(), g.estado());
				GameTestsV0.tirar(ajudante, g, j);
				o.tirar();
				ajudante.fail("a gárgula não golpeou (" + onde + ")");
			}
		});
	}

	// ---------------------------------------------------------------- 5 e 6: a volta e a pedra ao amanhecer

	@BeforeBatch(batch = "gargula_volta")
	public void antesVolta(ServerLevel l) {
		relogio(22_700L);
	}

	@AfterBatch(batch = "gargula_volta")
	public void depoisVolta(ServerLevel l) {
		soltar();
	}

	@GameTest(template = EMPTY_STRUCTURE, batch = "gargula_volta", timeoutTicks = 1460)
	public void aGargulaVoltaAoPoleiroEPetrifica(GameTestHelper ajudante) {
		volta(ajudante, false, new UUID(0x6A8L, 0x8000000000000105L));
	}

	@BeforeBatch(batch = "gargula_quebrado")
	public void antesQuebrado(ServerLevel l) {
		relogio(22_700L);
	}

	@AfterBatch(batch = "gargula_quebrado")
	public void depoisQuebrado(ServerLevel l) {
		soltar();
	}

	@GameTest(template = EMPTY_STRUCTURE, batch = "gargula_quebrado", timeoutTicks = 1460)
	public void oPoleiroQuebradoPetrificaNoChao(GameTestHelper ajudante) {
		volta(ajudante, true, new UUID(0x6A9L, 0x8000000000000106L));
	}

	/** O relógio de 22.700 a 24.100 (um por tique); a gárgula acordada solta longe do poleiro (o pilar de 6), com o poleiro quebrado ou não. */
	static void volta(GameTestHelper ajudante, boolean quebrado, UUID u) {
		volta(ajudante, quebrado, false, u);
	}

	/**
	 * Com o {@code aceso}: o bloco de luz invisível de nível 9 NO poleiro (a luz de bloco 9 nele: aceso) e a saliência de pedra em (2, 6, 4),
	 * cujo lugar de cima, (2, 7, 4), fica a 2 blocos da luz (a luz 7: escuro) e a 2 do poleiro: a borda escura mais perto (3.6).
	 */
	static void volta(GameTestHelper ajudante, boolean quebrado, boolean aceso, UUID u) {
		Obra o = new Obra(ajudante);
		o.chao(0, 0, 9, 9);
		o.pilar(2, 2, 6);
		if (aceso) {
			o.por(2, 6, 4, Blocks.STONE);
			BlockPos luz = ajudante.absolutePos(new BlockPos(2, 7, 2));
			ajudante.getLevel().setBlockAndUpdate(luz, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 9));
			o.postos.add(luz);
		}
		Gargula g = gargula(ajudante, 2, 7, 2, u);
		GameTestsV0.aoFim(ajudante, 1460, g);
		ajudante.onEachTick(() -> NoiteDoNether.relogioDosTestes = 22_700L + ajudante.getTick());
		ajudante.runAfterDelay(3, () -> {
			ajudante.assertTrue(g.poleiro() != null, "sem o poleiro");
			if (quebrado) {
				for (int y = 2; y <= 6; y++) {
					ajudante.getLevel().setBlockAndUpdate(ajudante.absolutePos(new BlockPos(2, y, 2)), Blocks.AIR.defaultBlockState());
				}
			}
			BlockPos solta = ajudante.absolutePos(new BlockPos(8, 5, 8));
			g.moveTo(solta.getX() + 0.5, solta.getY(), solta.getZ() + 0.5, 0.0F, 0.0F);
			g.forcarAcordada(true);
		});
		ajudante.runAfterDelay(1400, () -> {
			BlockPos p = g.poleiro();
			String onde = String.format(Locale.ROOT, "%.2f %.2f %.2f %s chão=%s", g.getX(), g.getY(), g.getZ(), g.estado(), g.onGround());
			ajudante.assertTrue(g.estado() == Gargula.Estado.PEDRA, "não petrificou: " + onde);
			ajudante.assertTrue(g.onGround() && !g.isNoGravity(), "petrificou no ar: " + onde);
			if (aceso) {
				BlockPos borda = ajudante.absolutePos(new BlockPos(2, 7, 4));
				int luzNoPoleiro = ajudante.getLevel().getBrightness(LightLayer.BLOCK, p);
				int luzNaBorda = ajudante.getLevel().getBrightness(LightLayer.BLOCK, borda);
				onde += String.format(Locale.ROOT, " (a luz no poleiro %d, na borda %d)", luzNoPoleiro, luzNaBorda);
				ajudante.assertTrue(luzNoPoleiro >= 8 && luzNaBorda < 8, "a obra do teste: " + onde);
				ajudante.assertTrue(Math.abs(g.getX() - (borda.getX() + 0.5)) <= 0.5 && Math.abs(g.getZ() - (borda.getZ() + 0.5)) <= 0.5
						&& Math.abs(g.getY() - borda.getY()) <= 0.5, "fora da borda escura " + borda + ": " + onde);
			} else if (!quebrado) {
				ajudante.assertTrue(Math.abs(g.getX() - (p.getX() + 0.5)) <= 0.5 && Math.abs(g.getZ() - (p.getZ() + 0.5)) <= 0.5
						&& Math.abs(g.getY() - p.getY()) <= 0.5, "fora do poleiro " + p + ": " + onde);
				ajudante.assertTrue(Math.abs(net.minecraft.util.Mth.wrapDegrees(g.getYRot() - g.giroDoPoleiro())) <= 1.0F, "o giro de origem");
			}
			DevilsDenDev.LOGGER.info("[medida] gárgula: a volta {}: {}", quebrado ? "(o poleiro quebrado)" : aceso ? "(o poleiro aceso)" : "", onde);
			GameTestsV0.tirar(ajudante, g);
			o.tirar();
			ajudante.succeed();
		});
	}

	// ---------------------------------------------------------------- 7: a luz

	@BeforeBatch(batch = "gargula_luz")
	public void antesLuz(ServerLevel l) {
		relogio(13_000L);
	}

	@AfterBatch(batch = "gargula_luz")
	public void depoisLuz(ServerLevel l) {
		soltar();
	}

	@GameTest(template = EMPTY_STRUCTURE, batch = "gargula_luz", timeoutTicks = 440)
	public void aLuzAfastaAGargula(GameTestHelper ajudante) {
		Obra o = new Obra(ajudante);
		o.chao(1, 1, 16, 4);
		o.pilar(2, 2, 10);
		// a luz 15 ao lado da cabeça do jogador
		o.por(15, 3, 3, Blocks.GLOWSTONE);
		Gargula g = gargula(ajudante, 2, 11, 2, new UUID(0x6AAL, 0x8000000000000107L));
		ServerPlayer j = jogador(ajudante, 14.5, 2, 2.5);
		float vida = j.getHealth();
		GameTestsV0.aoFim(ajudante, 440, g, j);
		ajudante.onEachTick(() -> {
			if (j.getHealth() < vida) {
				GameTestsV0.tirar(ajudante, g, j);
				o.tirar();
				ajudante.fail("a gárgula golpeou na luz");
			}
		});
		ajudante.runAfterDelay(420, () -> {
			GameTestsV0.tirar(ajudante, g, j);
			o.tirar();
			ajudante.succeed();
		});
	}

	// ---------------------------------------------------------------- 7b: o recuo de quem já caça (o facho e a luz que acende), a crítica de 04/12/2026

	@BeforeBatch(batch = "gargula_facho")
	public void antesFacho(ServerLevel l) {
		relogio(13_000L);
	}

	@AfterBatch(batch = "gargula_facho")
	public void depoisFacho(ServerLevel l) {
		soltar();
	}

	@GameTest(template = EMPTY_STRUCTURE, batch = "gargula_facho", timeoutTicks = 520)
	public void oFachoFazAGargulaRecuar(GameTestHelper ajudante) {
		recuo(ajudante, true, new UUID(0x6ACL, 0x8000000000000109L));
	}

	@BeforeBatch(batch = "gargula_acende")
	public void antesAcende(ServerLevel l) {
		relogio(13_000L);
	}

	@AfterBatch(batch = "gargula_acende")
	public void depoisAcende(ServerLevel l) {
		soltar();
	}

	@GameTest(template = EMPTY_STRUCTURE, batch = "gargula_acende", timeoutTicks = 520)
	public void aLuzQueAcendeFazAGargulaRecuar(GameTestHelper ajudante) {
		recuo(ajudante, false, new UUID(0x6ADL, 0x800000000000010AL));
	}

	/** O jogador olha para o meio da gárgula (o facho pede o cone de ±35°). */
	static void olharPara(ServerPlayer j, Gargula g) {
		double dx = g.getX() - j.getX();
		double dy = g.getY() + g.getBbHeight() * 0.5 - j.getEyeY();
		double dz = g.getZ() - j.getZ();
		float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
		float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.hypot(dx, dz)));
		j.setYRot(yaw);
		j.setXRot(pitch);
		j.setYHeadRot(yaw);
	}

	/**
	 * A gárgula no escuro caça o jogador (o poleiro a 6, o jogador a 10); quando ela chega a 5 ou menos no plano, a luz: com o {@code facho},
	 * a tocha na mão e o olhar nela (o {@code Percepcao.noFacho}); sem, a luz 15 posta ao lado da cabeça dele. A régua (3.7): em até 100
	 * tiques ela se afasta no plano 3 ou mais além de onde estava (o recuo é de 4 a 6), e nenhum golpe depois da luz, por 200 tiques.
	 */
	static void recuo(GameTestHelper ajudante, boolean facho, UUID u) {
		Obra o = new Obra(ajudante);
		o.chao(1, 1, 30, 30);
		o.pilar(2, 2, 6);
		Gargula g = gargula(ajudante, 2, 7, 2, u);
		ServerPlayer j = jogador(ajudante, 12.5, 2, 2.5);
		GameTestsV0.aoFim(ajudante, 520, g, j);
		long[] luz = {-1};
		double[] longe = {0.0, 0.0};
		float[] vida = {0.0F};
		ajudante.onEachTick(() -> {
			double d = Math.hypot(g.getX() - j.getX(), g.getZ() - j.getZ());
			long t = ajudante.getTick();
			if (luz[0] < 0) {
				if (g.getTarget() == j && d <= 5.0) {
					luz[0] = t;
					longe[0] = d;
					longe[1] = d;
					vida[0] = j.getHealth();
					if (facho) {
						j.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.TORCH));
						olharPara(j, g);
					} else {
						o.por(13, 3, 2, Blocks.GLOWSTONE);
					}
				}
				return;
			}
			if (facho) {
				olharPara(j, g);
			}
			longe[1] = Math.max(longe[1], d);
			if (t > luz[0] + 2 && j.getHealth() < vida[0]) {
				GameTestsV0.tirar(ajudante, g, j);
				o.tirar();
				ajudante.fail(String.format(Locale.ROOT, "golpeou depois da luz (%s), no tique %d", facho ? "o facho" : "a luz posta", t));
			}
			if (t == luz[0] + 100) {
				DevilsDenDev.LOGGER.info("[medida] {}", String.format(Locale.ROOT,
						"gárgula: %s no tique %d, com ela a %.2f no plano; em 100 tiques, a mais longe %.2f (o recuo %.2f)",
						facho ? "o facho" : "a luz posta", luz[0], longe[0], longe[1], longe[1] - longe[0]));
				if (longe[1] < longe[0] + 3.0) {
					GameTestsV0.tirar(ajudante, g, j);
					o.tirar();
					ajudante.fail(String.format(Locale.ROOT, "não recuou: de %.2f a no máximo %.2f", longe[0], longe[1]));
				}
			}
			if (t == luz[0] + 200) {
				GameTestsV0.tirar(ajudante, g, j);
				o.tirar();
				ajudante.succeed();
			}
		});
		ajudante.runAfterDelay(400, () -> {
			if (luz[0] < 0) {
				String onde = String.format(Locale.ROOT, "%.1f %.1f %.1f %s alvo=%s", g.getX(), g.getY(), g.getZ(), g.estado(), g.getTarget());
				GameTestsV0.tirar(ajudante, g, j);
				o.tirar();
				ajudante.fail("a gárgula não chegou perto antes da luz (" + onde + ")");
			}
		});
	}

	// ---------------------------------------------------------------- 7c: o teto de 3 por jogador (a crítica de 04/12/2026)

	@BeforeBatch(batch = "gargula_teto")
	public void antesTeto(ServerLevel l) {
		relogio(13_000L);
	}

	@AfterBatch(batch = "gargula_teto")
	public void depoisTeto(ServerLevel l) {
		soltar();
	}

	/**
	 * 4 gárgulas acordam ao mesmo tempo em 4 pilares de 4, a ~8,5 do jogador (com a resistência: não morre): em 300 tiques, nunca mais de 3
	 * caçam o mesmo jogador ({@code POR_JOGADOR}), e as 3 chegam a caçar juntas (o teto é o que segura a 4ª).
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "gargula_teto", timeoutTicks = 340)
	public void aQuartaGargulaNaoEscolheOJogador(GameTestHelper ajudante) {
		Obra o = new Obra(ajudante);
		o.chao(1, 1, 15, 15);
		int[][] pilares = {{2, 2}, {14, 2}, {2, 14}, {14, 14}};
		List<Gargula> gs = new ArrayList<>();
		for (int i = 0; i < 4; i++) {
			o.pilar(pilares[i][0], pilares[i][1], 4);
			gs.add(gargula(ajudante, pilares[i][0], 5, pilares[i][1], new UUID(0x6AEL + i, 0x800000000000010BL + i)));
		}
		ServerPlayer j = jogador(ajudante, 8.5, 2, 8.5);
		j.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 400, 4, false, false));
		List<Entity> todos = new ArrayList<>(gs);
		todos.add(j);
		Entity[] lista = todos.toArray(new Entity[0]);
		GameTestsV0.aoFim(ajudante, 340, lista);
		int[] maximo = {0};
		ajudante.onEachTick(() -> {
			int n = (int) gs.stream().filter(g -> g.getTarget() == j).count();
			maximo[0] = Math.max(maximo[0], n);
			if (n > ParametrosDaGargula.POR_JOGADOR) {
				GameTestsV0.tirar(ajudante, lista);
				o.tirar();
				ajudante.fail(n + " gárgulas caçam o mesmo jogador no tique " + ajudante.getTick());
			}
		});
		ajudante.runAfterDelay(300, () -> {
			DevilsDenDev.LOGGER.info("[medida] gárgula: 4 acordadas em volta de 1 jogador: no máximo {} caçando juntas em 300 tiques", maximo[0]);
			GameTestsV0.tirar(ajudante, lista);
			o.tirar();
			ajudante.assertTrue(maximo[0] == ParametrosDaGargula.POR_JOGADOR, "o máximo caçando junto: " + maximo[0]);
			ajudante.succeed();
		});
	}

	// ---------------------------------------------------------------- 7d: o poleiro aceso (3.6; a crítica de 04/12/2026)

	@BeforeBatch(batch = "gargula_aceso")
	public void antesAceso(ServerLevel l) {
		relogio(22_700L);
	}

	@AfterBatch(batch = "gargula_aceso")
	public void depoisAceso(ServerLevel l) {
		soltar();
	}

	@GameTest(template = EMPTY_STRUCTURE, batch = "gargula_aceso", timeoutTicks = 1460)
	public void oPoleiroAcesoElaPousaNaBordaEscura(GameTestHelper ajudante) {
		volta(ajudante, false, true, new UUID(0x6B2L, 0x8000000000000110L));
	}

	// ---------------------------------------------------------------- 8: a bolha

	@BeforeBatch(batch = "gargula_bolha")
	public void antesBolha(ServerLevel l) {
		NoiteDoNether.relogioDosTestes = 13_000L;
		Gargula.bolhaDosTestes = Boolean.TRUE;
	}

	@AfterBatch(batch = "gargula_bolha")
	public void depoisBolha(ServerLevel l) {
		soltar();
	}

	@GameTest(template = EMPTY_STRUCTURE, batch = "gargula_bolha", timeoutTicks = 140)
	public void naBolhaElaNaoAcorda(GameTestHelper ajudante) {
		Obra o = new Obra(ajudante);
		o.chao(1, 1, 5, 5);
		Gargula g = gargula(ajudante, 3, 2, 3, new UUID(0x6ABL, 0x8000000000000108L));
		GameTestsV0.aoFim(ajudante, 140, g);
		ajudante.onEachTick(() -> {
			if (g.estado() != Gargula.Estado.PEDRA) {
				GameTestsV0.tirar(ajudante, g);
				o.tirar();
				ajudante.fail("acordou na bolha");
			}
		});
		ajudante.runAfterDelay(120, () -> {
			GameTestsV0.tirar(ajudante, g);
			o.tirar();
			ajudante.succeed();
		});
	}

	// ---------------------------------------------------------------- 9: a medida (a seção 10)

	/** Um tique como o do nível ({@code ServerLevel.tickNonPassenger}: o tickCount sobe antes do tick). */
	static void umTique(Gargula g) {
		g.tickCount++;
		g.tick();
	}

	@BeforeBatch(batch = "gargula_medida")
	public void antesMedida(ServerLevel l) {
		relogio(6_000L);
	}

	@AfterBatch(batch = "gargula_medida")
	public void depoisMedida(ServerLevel l) {
		soltar();
	}

	@GameTest(template = EMPTY_STRUCTURE, batch = "gargula_medida", timeoutTicks = 200)
	public void aMedidaDasEstatuasDePedra(GameTestHelper ajudante) {
		Obra o = new Obra(ajudante);
		o.chao(0, 0, 7, 7);
		List<Gargula> todas = new ArrayList<>();
		for (int i = 0; i < 40; i++) {
			todas.add(gargula(ajudante, i % 8, 2, i / 8, new UUID(0x700L + i, 0x8000000000000200L + i)));
		}
		Entity[] lista = todas.toArray(new Entity[0]);
		GameTestsV0.aoFim(ajudante, 200, lista);
		ajudante.runAfterDelay(20, () -> {
			// o aquecimento, depois 200 tiques de todas, cronometrados
			for (int k = 0; k < 50; k++) {
				todas.forEach(GameTestsGargula::umTique);
			}
			long t0 = System.nanoTime();
			for (int k = 0; k < 200; k++) {
				todas.forEach(GameTestsGargula::umTique);
			}
			double ms = (System.nanoTime() - t0) / 1.0e6 / 200.0;
			DevilsDenDev.LOGGER.info("[medida] {}", String.format(Locale.ROOT, "gárgula: 40 de pedra de dia: %.4f ms por tique (a régua: <= 0,5)", ms));
			boolean pedra = todas.stream().allMatch(Gargula::dePedra);
			GameTestsV0.tirar(ajudante, lista);
			o.tirar();
			ajudante.assertTrue(pedra, "alguma saiu da pedra de dia");
			ajudante.assertTrue(ms <= 0.5, "40 de pedra custam " + ms + " ms por tique");
			ajudante.succeed();
		});
	}
}
