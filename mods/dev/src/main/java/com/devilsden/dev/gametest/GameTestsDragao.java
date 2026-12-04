package com.devilsden.dev.gametest;

import com.devilsden.criaturas.novas.RegistroDasNovas;
import com.devilsden.criaturas.novas.comum.ParametrosDasNovas;
import com.devilsden.criaturas.novas.dragao.ContaDoMergulho;
import com.devilsden.criaturas.novas.dragao.DragaoDeformado;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * OS GAMETESTS DO DRAGÃO DEFORMADO (as criaturas novas, 04/12/2026; a especificação 08, seção 9.2, com a correção E3). A base escreveu o 1º
 * (o tipo registrado); a frente {@code novo-dragao} acrescenta os 5 do comportamento, cada um num lote só dele:
 * <ol>
 * <li>{@link #oDragaoMergulhaEMorde}: o jogador no escuro, o dragão a +24; em ≤ 400 tiques a vida do jogador cai, e em ≤ 100 tiques depois
 * do golpe o dragão está ≥ 8 blocos acima dele;</li>
 * <li>{@link #aLuzAfastaODragao}: a luz de bloco ≥ 8 nos olhos do jogador (a pedra luminosa ao lado); em 600 tiques nenhum golpe, nenhum
 * mergulho, e o dragão nunca abaixo do jogador + 8;</li>
 * <li>{@link #oFachoAbortaOMergulho}: o mergulho começa no escuro; o jogador pega a tocha e olha para o dragão; o mergulho é cortado pela
 * luz (a ≤ 8 blocos, o alcance do facho) e não há golpe;</li>
 * <li>{@link #oDragaoNaoEntraNoTeto}: o jogador debaixo de uma laje; nenhum mergulho em 600 tiques;</li>
 * <li>{@link #oDragaoNaoSomeAVista} (a E3): o dragão a +30 sobre uma torre de 90, o jogador na rua a 20; em 1.200 tiques o dragão continua
 * no mundo.</li>
 * </ol>
 * O jogador é o de teste em sobrevivência ({@code GameTestsV0.jogadorEmSobrevivencia}); o piso de pedra é posto pelo teste e tirado no fim.
 */
public class GameTestsDragao implements FabricGameTest {
	@GameTest(template = EMPTY_STRUCTURE, batch = "dragao_tipo")
	public void oTipoRegistrado(GameTestHelper ajudante) {
		Mob m = RegistroDasNovas.DRAGAO.create(ajudante.getLevel());
		ajudante.assertTrue(m != null, "não criou");
		ajudante.assertTrue(Math.abs(m.getMaxHealth() - ParametrosDasNovas.DRAGAO_VIDA) < 1e-6, "a vida: " + m.getMaxHealth());
		ajudante.succeed();
	}

	// ---------------------------------------------------------------- o palco

	/** O piso de pedra 7 x 7 em y 1 (relativo), centrado em (cx, cz); o jogador fica em y 2. */
	static void piso(GameTestHelper a, int cx, int cz) {
		for (int x = cx - 3; x <= cx + 3; x++) {
			for (int z = cz - 3; z <= cz + 3; z++) {
				a.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
			}
		}
	}

	static void limpar(GameTestHelper a, int x0, int y0, int z0, int x1, int y1, int z1) {
		ServerLevel l = a.getLevel();
		for (BlockPos p : BlockPos.betweenClosed(a.absolutePos(new BlockPos(x0, y0, z0)), a.absolutePos(new BlockPos(x1, y1, z1)))) {
			if (!l.getBlockState(p).isAir()) {
				l.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
			}
		}
	}

	static ServerPlayer jogador(GameTestHelper a, int x, int z) {
		ServerPlayer j = GameTestsV0.jogadorEmSobrevivencia(a);
		BlockPos p = a.absolutePos(new BlockPos(x, 2, z));
		j.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0.0F, 0.0F);
		j.setHealth(j.getMaxHealth());
		return j;
	}

	static DragaoDeformado dragao(GameTestHelper a, ServerPlayer j, double dx, double dy, double dz) {
		DragaoDeformado d = RegistroDasNovas.DRAGAO.create(a.getLevel());
		d.moveTo(j.getX() + dx, j.getY() + dy, j.getZ() + dz, 0.0F, 0.0F);
		a.getLevel().addFreshEntity(d);
		return GameTestsV0.soDoTeste(a, d);
	}

	// ---------------------------------------------------------------- 1. o mergulho e a mordida

	@GameTest(template = EMPTY_STRUCTURE, batch = "dragao_mergulha", timeoutTicks = 560)
	public void oDragaoMergulhaEMorde(GameTestHelper a) {
		piso(a, 2, 2);
		ServerPlayer j = jogador(a, 2, 2);
		DragaoDeformado d = dragao(a, j, 0.0, 24.0, 0.0);
		GameTestsV0.aoFim(a, 560, d, j);
		int luz = a.getLevel().getBrightness(LightLayer.BLOCK, BlockPos.containing(j.getEyePosition()));
		a.assertTrue(luz < 8, "o jogador não está no escuro: luz " + luz);
		float vida = j.getHealth();
		long[] golpe = {-1};
		a.onEachTick(() -> {
			long t = a.getTick();
			if (golpe[0] < 0) {
				if (j.getHealth() < vida) {
					golpe[0] = t;
				} else if (t > 400) {
					a.fail("nenhum golpe em 400 tiques: mergulhos " + d.mergulhos + ", fim " + d.ultimoFim + ", fase " + d.fase());
				}
				return;
			}
			if (d.getY() >= j.getY() + 8.0) {
				GameTestsV0.tirar(a, d, j);
				limpar(a, -1, 1, -1, 5, 1, 5);
				a.succeed();
			} else if (t - golpe[0] > 100) {
				a.fail("100 tiques depois do golpe, o dragão ainda a " + String.format("%.1f", d.getY() - j.getY()) + " do jogador");
			}
		});
	}

	// ---------------------------------------------------------------- 2. a luz afasta

	@GameTest(template = EMPTY_STRUCTURE, batch = "dragao_luz", timeoutTicks = 660)
	public void aLuzAfastaODragao(GameTestHelper a) {
		piso(a, 2, 2);
		a.setBlock(new BlockPos(3, 3, 2), Blocks.GLOWSTONE);
		ServerPlayer j = jogador(a, 2, 2);
		DragaoDeformado d = dragao(a, j, 0.0, 24.0, 0.0);
		GameTestsV0.aoFim(a, 660, d, j);
		float vida = j.getHealth();
		a.onEachTick(() -> {
			long t = a.getTick();
			if (t == 5) {
				int luz = a.getLevel().getBrightness(LightLayer.BLOCK, BlockPos.containing(j.getEyePosition()));
				a.assertTrue(luz >= 8, "a luz nos olhos: " + luz);
			}
			a.assertTrue(j.getHealth() >= vida, "o golpe na luz (tique " + t + ")");
			a.assertTrue(d.getY() >= j.getY() + 8.0, "o dragão desceu a " + String.format("%.1f", d.getY() - j.getY()) + " (tique " + t + ")");
			if (t >= 600) {
				a.assertTrue(d.mergulhos == 0, "mergulhou na luz: " + d.mergulhos);
				a.assertTrue(d.getTarget() == j, "o dragão perdeu o jogador (o teste não provaria nada)");
				GameTestsV0.tirar(a, d, j);
				limpar(a, -1, 1, -1, 5, 3, 5);
				a.succeed();
			}
		});
	}

	// ---------------------------------------------------------------- 3. o facho corta o mergulho

	@GameTest(template = EMPTY_STRUCTURE, batch = "dragao_facho", timeoutTicks = 600)
	public void oFachoAbortaOMergulho(GameTestHelper a) {
		piso(a, 2, 2);
		ServerPlayer j = jogador(a, 2, 2);
		DragaoDeformado d = dragao(a, j, 0.0, 16.0, 0.0);
		GameTestsV0.aoFim(a, 600, d, j);
		float vida = j.getHealth();
		long[] corte = {-1};
		boolean[] tocha = {false};
		a.onEachTick(() -> {
			long t = a.getTick();
			if (!tocha[0]) {
				if (d.fase() == DragaoDeformado.Fase.MERGULHO) {
					// o mergulho começou no escuro: a tocha na mão, o olhar nele
					j.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.TORCH));
					tocha[0] = true;
				} else if (t > 400) {
					a.fail("nenhum mergulho em 400 tiques");
				}
				return;
			}
			j.lookAt(EntityAnchorArgument.Anchor.EYES, d.position().add(0.0, d.getBbHeight() * 0.5, 0.0));
			a.assertTrue(j.getHealth() >= vida, "o golpe com o facho");
			if (corte[0] < 0 && d.cortesPelaLuz > 0) {
				corte[0] = t;
				a.assertTrue(d.ultimoFim == ContaDoMergulho.Fim.LUZ, "o fim: " + d.ultimoFim);
				a.assertTrue(d.golpes == 0, "golpes: " + d.golpes);
			}
			if (corte[0] >= 0 && t - corte[0] >= 60) {
				a.assertTrue(d.golpes == 0, "golpes depois do corte: " + d.golpes);
				GameTestsV0.tirar(a, d, j);
				limpar(a, -1, 1, -1, 5, 1, 5);
				a.succeed();
			}
		});
	}

	// ---------------------------------------------------------------- 4. o teto

	@GameTest(template = EMPTY_STRUCTURE, batch = "dragao_teto", timeoutTicks = 660)
	public void oDragaoNaoEntraNoTeto(GameTestHelper a) {
		piso(a, 2, 2);
		for (int x = 0; x <= 4; x++) {
			for (int z = 0; z <= 4; z++) {
				a.setBlock(new BlockPos(x, 4, z), Blocks.STONE_SLAB);
			}
		}
		ServerPlayer j = jogador(a, 2, 2);
		DragaoDeformado d = dragao(a, j, 0.0, 24.0, 0.0);
		GameTestsV0.aoFim(a, 660, d, j);
		float vida = j.getHealth();
		a.onEachTick(() -> {
			long t = a.getTick();
			a.assertTrue(d.mergulhos == 0, "mergulhou no jogador debaixo da laje (tique " + t + ")");
			a.assertTrue(j.getHealth() >= vida, "o golpe debaixo da laje");
			if (t >= 600) {
				a.assertTrue(d.getTarget() == j, "o dragão perdeu o jogador (o teste não provaria nada)");
				GameTestsV0.tirar(a, d, j);
				limpar(a, -1, 1, -1, 5, 4, 5);
				a.succeed();
			}
		});
	}

	// ---------------------------------------------------------------- 5. não some à vista (a E3)

	@GameTest(template = EMPTY_STRUCTURE, batch = "dragao_some", timeoutTicks = 1260)
	public void oDragaoNaoSomeAVista(GameTestHelper a) {
		for (int y = 1; y <= 90; y++) {
			a.setBlock(new BlockPos(2, y, 2), Blocks.STONE);
		}
		piso(a, 22, 2);
		ServerPlayer j = jogador(a, 22, 2);
		j.setInvulnerable(true);
		BlockPos topo = a.absolutePos(new BlockPos(2, 91, 2));
		DragaoDeformado d = RegistroDasNovas.DRAGAO.create(a.getLevel());
		d.moveTo(topo.getX() + 0.5, topo.getY() + 30.0, topo.getZ() + 0.5, 0.0F, 0.0F);
		a.getLevel().addFreshEntity(d);
		GameTestsV0.soDoTeste(a, d);
		GameTestsV0.aoFim(a, 1260, d, j);
		a.onEachTick(() -> {
			long t = a.getTick();
			a.assertTrue(!d.isRemoved(), "o dragão sumiu à vista no tique " + t + " (a " + String.format("%.0f", d.distanceTo(j)) + ")");
			if (t >= 1200) {
				GameTestsV0.tirar(a, d, j);
				limpar(a, 2, 1, 2, 2, 90, 2);
				limpar(a, 19, 1, -1, 25, 1, 5);
				a.succeed();
			}
		});
	}
}
