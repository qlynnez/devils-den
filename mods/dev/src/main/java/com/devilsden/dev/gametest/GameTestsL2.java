package com.devilsden.dev.gametest;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.devilsden.carros.BlocosCarros;
import com.devilsden.carros.Carro;
import com.devilsden.carros.Estacionar;
import com.devilsden.carros.Mecanismo;
import com.devilsden.carros.Pegada;
import com.devilsden.carros.Postura;
import com.devilsden.carros.TipoDeCarro;
import com.devilsden.carros.bloco.BlocoMiudo;
import com.devilsden.carros.bloco.CarroBlockEntity;
import com.devilsden.carros.bloco.ParteDoCarro;
import com.devilsden.carros.loot.AbrirVeiculo;
import com.devilsden.carros.loot.CompartimentosDoVeiculo;
import com.devilsden.carros.loot.ContainerDoVeiculo;
import com.devilsden.carros.loot.LootDoVeiculo;
import com.devilsden.ruinas.loot.Vasculhar;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Os GameTests da L2: o loot nos veículos (a Alpha jogável, o pacote 1, 20/11/2026; a lista em docs/design/estudos/alpha-jogavel/lista-l2.md,
 * a seção 4). SÓ a L2 escreve aqui (as famílias dev-l2 e dev-gt-l2). Rodam no trem, depois do build: gradlew.bat :dev:runGametest (um mundo
 * plano novo, no criativo).
 * <p>
 * O que provam no jogo de verdade: a traseira do ônibus e a do caminhão-baú abrem por trás com o jogador a mais de 5 blocos do bloco da
 * ficha (a caixa do ContainerOpenersCounter do jogo) e a tela fica aberta 10 s (o ServerPlayer.tick confere o stillValid a cada tique);
 * longe do ponto clicado, ela fecha; a ficha que vai ao cliente (a atualização e o pacote do chunk) não leva o loot; quebrar derrama. Os
 * veículos ficam no alto (o ALTO acima do teste), longe do chão dos testes das outras frentes, e saem no fim.
 * <p>
 * O PACOTE 2 (20/11/2026; a lista-l2.md, a seção 3): a cabine da locomotiva, a porta do contêiner de 40 e a CARRETA (a de contêiner do
 * aeroporto) abertas com o jogador a mais de 5 blocos da ficha ficam abertas 10 s; o tonel do avião abre o porão por baixo e o bagageiro de
 * mão por cima (pelo pedaço: a seção); os miúdos vasculham uma vez (a forma aberta, a marca no anexo, a forma vazia).
 */
public class GameTestsL2 implements FabricGameTest {
	/** A altura acima do teste onde os veículos ficam. */
	static final int ALTO = 40;

	@GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 400)
	public void aTraseiraDoOnibusFicaAberta(GameTestHelper ajudante) {
		traseiraFicaAberta(ajudante, TipoDeCarro.ONIBUS, ALTO);
	}

	@GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 400)
	public void aTraseiraDoCaminhaoBauFicaAberta(GameTestHelper ajudante) {
		traseiraFicaAberta(ajudante, TipoDeCarro.CAMINHAO_BAU, ALTO + 12);
	}

	/** Quebrar o veículo derrama o que ele guarda (o porta-malas com um pão posto à mão, mais o que a tabela der). */
	@GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
	public void quebrarDerrama(GameTestHelper ajudante) {
		ServerLevel level = ajudante.getLevel();
		Carro c = por(ajudante, TipoDeCarro.SEDA, ALTO + 24);
		CarroBlockEntity be = ficha(level, c);
		ajudante.assertTrue(be != null, "o sedã sem a ficha");
		be.planejarLoot(level.getSeed(), true);
		LootDoVeiculo loot = be.lootPlanejado(level.getSeed());
		for (LootDoVeiculo.Guarda g : loot.guardas()) {
			g.desembrulhar(level, Vec3.atCenterOf(be.getBlockPos()), null);
		}
		// um pão posto à mão no 1º lugar do 1º compartimento: nunca vazio
		loot.guardas().iterator().next().itens().set(0, new ItemStack(Items.BREAD));
		int tinha = 0;
		for (LootDoVeiculo.Guarda g : loot.guardas()) {
			for (ItemStack s : g.itens()) {
				tinha += s.getCount();
			}
		}
		AABB caixa = new AABB(be.getBlockPos()).inflate(TipoDeCarro.ALCANCE + 2);
		int antes = 0;
		for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, caixa)) {
			antes += e.getItem().getCount();
		}
		level.destroyBlock(be.getBlockPos(), false);
		int caiu = -antes;
		for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, caixa)) {
			caiu += e.getItem().getCount();
			e.discard();
		}
		ajudante.assertTrue(caiu == tinha, "quebrar derramou " + caiu + " itens de " + tinha);
		ajudante.assertTrue(level.getBlockEntity(be.getBlockPos()) == null, "a ficha ficou depois de quebrar");
		ajudante.succeed();
	}

	// ------------------------------------------------------------------------------------ o pacote 2 (20/11/2026)

	/** A cabine da locomotiva (na frente, a ~8 blocos do meio): aberta pela porta da frente, fica aberta 10 s; atrás é a casa de máquinas. */
	@GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 400)
	public void aCabineDaLocomotivaFicaAberta(GameTestHelper ajudante) {
		ficaAberta(ajudante, TipoDeCarro.LOCOMOTIVA, 0, ALTO + 36, false, 1.2, "cabine");
	}

	/** A porta do contêiner de 40 pés (a ~6 blocos do meio), por trás: a carga, aberta 10 s. */
	@GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 400)
	public void aPortaDoConteinerFicaAberta(GameTestHelper ajudante) {
		ficaAberta(ajudante, TipoDeCarro.CONTEINER_40, 0, ALTO + 48, true, 1.2, "carga");
	}

	/**
	 * A CARRETA (a de contêiner do aeroporto, a MAQUINA): o contêiner de porão aberto por trás, com o jogador a 4 blocos do ponto e a mais de
	 * 5 do bloco da ficha (a caixa do ContainerOpenersCounter do jogo): a tela fica aberta 10 s.
	 */
	@GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 400)
	public void aCarretaFicaAberta(GameTestHelper ajudante) {
		TipoDeCarro t = TipoDeCarro.CARRETA_DE_CONTEINER;
		ficaAberta(ajudante, t, t.bit("conteiner"), ALTO + 60, true, 4.0, "conteiner");
	}

	/**
	 * O AVIÃO POR SEÇÃO E PELA ALTURA: o tonel do jato médio, clicado num pedaço abaixo do piso (o caminho do pedaço: o mestreDe acha a
	 * seção), abre o porão de 27 lugares; acima do piso, o bagageiro de mão de 18.
	 */
	@GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
	public void oTonelAbrePorBaixoEPorCima(GameTestHelper ajudante) {
		ServerLevel level = ajudante.getLevel();
		Carro c = por(ajudante, TipoDeCarro.AVIAO_JM_TONEL_A, 0, ALTO + 72);
		CarroBlockEntity be = ficha(level, c);
		ajudante.assertTrue(be != null, "o tonel sem a ficha");
		be.planejarLoot(level.getSeed(), true);
		ServerPlayer jogador = ajudante.makeMockServerPlayerInLevel();
		String[] nomes = {"porao", "bagageiro"};
		int[] lugares = {27, 18};
		double[] alturas = {-1.0, 0.5};
		for (int i = 0; i < 2; i++) {
			double[] w = CompartimentosDoVeiculo.noMundo(be.carro(), 0.4, alturas[i], 0);
			BlockPos celula = BlockPos.containing(w[0], w[1], w[2]);
			BlockPos dono = ParteDoCarro.mestreDe(level, celula);
			ajudante.assertTrue(be.getBlockPos().equals(dono), nomes[i] + ": a célula " + celula.toShortString() + " não achou a seção (" + dono + ")");
			jogador.moveTo(w[0] + 3, c.chao() - 2, w[2], 0, 0);
			InteractionResult r = AbrirVeiculo.usar(level, dono, jogador, new Vec3(w[0], w[1], w[2]));
			ajudante.assertTrue(r == InteractionResult.CONSUME, nomes[i] + ": o clique deu " + r);
			AbstractContainerMenu menu = jogador.containerMenu;
			ajudante.assertTrue(menu != jogador.inventoryMenu && menu.slots.get(0).container instanceof ContainerDoVeiculo, nomes[i] + ": sem a tela");
			ContainerDoVeiculo k = (ContainerDoVeiculo) menu.slots.get(0).container;
			ajudante.assertTrue(nomes[i].equals(k.guarda().nome()) && k.getContainerSize() == lugares[i],
					"abriu o " + k.guarda().nome() + " de " + k.getContainerSize() + ", e não o " + nomes[i] + " de " + lugares[i]);
			jogador.closeContainer();
		}
		level.getServer().getPlayerList().remove(jogador);
		tirar(level, c);
		ajudante.succeed();
	}

	/**
	 * OS MIÚDOS VASCULHAM UMA VEZ: a mala fechada passa à aberta (a forma 2) e o 2º clique não solta nada; a mala de bordo (sem forma aberta)
	 * fica marcada no anexo do chunk; a bolsa murcha (vazia pelo desenho) não solta nada e fica marcada; a chapa retorcida não guarda.
	 */
	@GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
	public void osMiudosVasculhamUmaVez(GameTestHelper ajudante) {
		ServerLevel level = ajudante.getLevel();
		BlockPos base = ajudante.absolutePos(new BlockPos(1, ALTO + 84, 1));
		ServerPlayer jogador = ajudante.makeMockServerPlayerInLevel();
		jogador.moveTo(base.getX() + 0.5, base.getY(), base.getZ() - 2.5, 0, 0);
		BlockPos mala = base;
		BlockPos bordo = base.east(2);
		BlockPos bolsa = base.east(4);
		BlockPos chapa = base.east(6);
		for (BlockPos p : List.of(mala, bordo, bolsa, chapa)) {
			level.setBlock(p.below(), Blocks.SMOOTH_STONE.defaultBlockState(), 3);
		}
		level.setBlock(mala, BlocosCarros.MALA.estado(0, 0, 0), 3);
		level.setBlock(bordo, BlocosCarros.MALA_DE_BORDO.estado(0, 1, 0), 3);
		level.setBlock(bolsa, BlocosCarros.BOLSA_DE_VIAGEM.estado(1, 2, 0), 3);
		level.setBlock(chapa, BlocosCarros.CHAPA_RETORCIDA.estado(0, 0, 0), 3);
		clicar(level, jogador, mala);
		ajudante.assertTrue(level.getBlockState(mala).getValue(BlocoMiudo.FORMA) == 2, "a mala vasculhada não passou à aberta");
		ajudante.assertTrue(clicar(level, jogador, mala) == 0, "o 2º clique na mala soltou itens");
		clicar(level, jogador, bordo);
		ajudante.assertTrue(level.getBlockState(bordo).getValue(BlocoMiudo.FORMA) == 0 && Vasculhar.jaVasculhado(level, bordo),
				"a mala de bordo não ficou marcada no anexo");
		ajudante.assertTrue(clicar(level, jogador, bordo) == 0, "o 2º clique na mala de bordo soltou itens");
		ajudante.assertTrue(clicar(level, jogador, bolsa) == 0 && Vasculhar.jaVasculhado(level, bolsa), "a bolsa murcha soltou itens ou não ficou marcada");
		ajudante.assertTrue(level.getBlockState(chapa).use(level, jogador, InteractionHand.MAIN_HAND,
				new BlockHitResult(Vec3.atCenterOf(chapa), Direction.UP, chapa, false)) == InteractionResult.PASS, "a chapa retorcida guardou");
		for (BlockPos p : List.of(mala, bordo, bolsa, chapa)) {
			level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
			level.setBlock(p.below(), Blocks.AIR.defaultBlockState(), 3);
		}
		level.getServer().getPlayerList().remove(jogador);
		ajudante.succeed();
	}

	/** O clique do jogador no miúdo (o use do bloco); devolve os itens que caíram (e os tira do chão). */
	private static int clicar(ServerLevel level, ServerPlayer jogador, BlockPos p) {
		AABB caixa = new AABB(p).inflate(1.5);
		int antes = 0;
		for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, caixa)) {
			antes += e.getItem().getCount();
		}
		level.getBlockState(p).use(level, jogador, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(p), Direction.UP, p, false));
		int caiu = -antes;
		for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, caixa)) {
			caiu += e.getItem().getCount();
			e.discard();
		}
		return caiu;
	}

	private static void traseiraFicaAberta(GameTestHelper ajudante, TipoDeCarro tipo, int alto) {
		ficaAberta(ajudante, tipo, 0, alto, true, 1.2, null);
	}

	/**
	 * O clique por trás (logo atrás da traseira) ou pela frente (a porta da frente, do lado direito), com o jogador 'fora' blocos para fora
	 * do ponto; a tela é a do compartimento 'esperado' (null: qualquer um) e fica aberta 10 s.
	 */
	private static void ficaAberta(GameTestHelper ajudante, TipoDeCarro tipo, int extras, int alto, boolean tras, double fora, String esperado) {
		ServerLevel level = ajudante.getLevel();
		Carro c = por(ajudante, tipo, extras, alto);
		CarroBlockEntity be = ficha(level, c);
		ajudante.assertTrue(be != null, tipo.nome() + " sem a ficha");
		be.planejarLoot(level.getSeed(), true);
		double meio = tipo.comprimento / 32.0;
		double lado = tipo.largura / 32.0 + 0.1;
		double[] p = tras ? CompartimentosDoVeiculo.noMundo(be.carro(), 0, 0.6, meio + 0.1)
				: CompartimentosDoVeiculo.noMundo(be.carro(), lado, 0.6, -meio + 0.4);
		double[] o = tras ? CompartimentosDoVeiculo.noMundo(be.carro(), 0, 0, meio + 0.1 + fora)
				: CompartimentosDoVeiculo.noMundo(be.carro(), lado + fora, 0, -meio + 0.4);
		Vec3 ponto = new Vec3(p[0], p[1], p[2]);
		ServerPlayer jogador = ajudante.makeMockServerPlayerInLevel();
		jogador.moveTo(o[0], c.chao(), o[2], 0, 0);
		BlockPos f = be.getBlockPos();
		double aFicha = Math.sqrt(jogador.distanceToSqr(f.getX() + 0.5, f.getY() + 0.5, f.getZ() + 0.5));
		ajudante.assertTrue(aFicha > 5, tipo.nome() + ": o jogador a " + aFicha + " blocos da ficha (o teste pede mais de 5)");
		ajudante.assertTrue(jogador.distanceToSqr(ponto) <= ContainerDoVeiculo.DISTANCIA * ContainerDoVeiculo.DISTANCIA,
				tipo.nome() + ": o jogador longe do ponto já no clique");
		InteractionResult r = AbrirVeiculo.usar(level, f, jogador, ponto);
		ajudante.assertTrue(r == InteractionResult.CONSUME, tipo.nome() + ": o clique " + (tras ? "por trás" : "pela frente") + " deu " + r);
		AbstractContainerMenu menu = jogador.containerMenu;
		ajudante.assertTrue(menu != jogador.inventoryMenu && menu.slots.get(0).container instanceof ContainerDoVeiculo,
				tipo.nome() + ": a tela não é a do compartimento");
		if (esperado != null) {
			String aberto = ((ContainerDoVeiculo) menu.slots.get(0).container).guarda().nome();
			ajudante.assertTrue(esperado.equals(aberto), tipo.nome() + ": abriu o " + aberto + ", e não o " + esperado);
		}
		// a ficha que vai ao cliente: nem a atualização nem o pacote do chunk (o getUpdateTag) levam o loot
		ajudante.assertTrue(be.saveWithoutMetadata().contains(LootDoVeiculo.ETIQUETA), "o disco sem o loot");
		ajudante.assertFalse(be.getUpdateTag().contains(LootDoVeiculo.ETIQUETA), "o getUpdateTag com o loot");
		ClientboundBlockEntityDataPacket pacote = ClientboundBlockEntityDataPacket.create(be);
		ajudante.assertTrue(pacote.getTag() == null || !pacote.getTag().contains(LootDoVeiculo.ETIQUETA), "a atualização com o loot");
		// 10 s depois, a mesma tela; depois, o jogador longe do ponto, e ela fecha no tique seguinte
		ajudante.runAfterDelay(200, () -> {
			ajudante.assertTrue(jogador.containerMenu == menu, tipo.nome() + ": a tela fechou antes de 10 s");
			ajudante.assertTrue(menu.stillValid(jogador), tipo.nome() + ": o stillValid falhou aos 10 s");
			jogador.moveTo(o[0] + 30, c.chao(), o[2], 0, 0);
		});
		ajudante.runAfterDelay(206, () -> {
			ajudante.assertTrue(jogador.containerMenu == jogador.inventoryMenu, tipo.nome() + ": longe do ponto, a tela não fechou");
			level.getServer().getPlayerList().remove(jogador);
			tirar(level, c);
			ajudante.succeed();
		});
	}

	/** Põe o veículo de frente para o sul (o rumo 0) no chão de pedra, 'alto' acima do teste, e devolve o Carro posto. */
	static Carro por(GameTestHelper ajudante, TipoDeCarro tipo, int alto) {
		return por(ajudante, tipo, 0, alto);
	}

	/** O mesmo, com os acessórios 'extras' (o pacote 2: o contêiner da carreta); a seção de avião com o fundo das caixas no chão. */
	static Carro por(GameTestHelper ajudante, TipoDeCarro tipo, int extras, int alto) {
		ServerLevel level = ajudante.getLevel();
		BlockPos base = ajudante.absolutePos(new BlockPos(1, alto, 1));
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		int meio = tipo.comprimento / 32 + 2;
		for (int x = base.getX() - 3; x <= base.getX() + 3; x++) {
			for (int z = base.getZ() - meio; z <= base.getZ() + meio; z++) {
				level.setBlock(pos.set(x, base.getY() - 1, z), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
			}
		}
		// a seção de avião: o chão dela é o eixo da fuselagem
		double chao = base.getY();
		if (tipo.aviao() && tipo.caixasDoAviao() != null) {
			int fundo = 0;
			for (int[] cx : tipo.caixasDoAviao()) {
				if (cx.length == 6) {
					fundo = Math.min(fundo, cx[1]);
				}
			}
			chao -= fundo / 16.0;
		}
		Carro c = new Carro(tipo, base.getX() + 0.5, base.getZ() + 0.5, chao, 0, 0, 0, Postura.Apoio.CHAO, 0x8E8F86, -1, 1, 0, 0, -1, -1, 0, extras,
				0, 7L);
		for (int chx = Math.floorDiv(base.getX() - 3, 16); chx <= Math.floorDiv(base.getX() + 3, 16); chx++) {
			for (int chz = Math.floorDiv(base.getZ() - meio, 16); chz <= Math.floorDiv(base.getZ() + meio, 16); chz++) {
				Estacionar.colocar(level, c, Mecanismo.REPOUSO, chx * 16, chz * 16, pos, null);
			}
		}
		return c;
	}

	/** A ficha do veículo posto (a coluna do meio), ou null. */
	@Nullable
	static CarroBlockEntity ficha(ServerLevel level, Carro c) {
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			if (cel.x() == c.mestreX() && cel.z() == c.mestreZ() && level.getBlockEntity(new BlockPos(cel.x(), cel.y(), cel.z())) instanceof CarroBlockEntity be) {
				return be;
			}
		}
		return null;
	}

	/** Tira o veículo sem derramar (o Clearable antes do ar) e o chão de pedra. */
	static void tirar(ServerLevel level, Carro c) {
		CarroBlockEntity be = ficha(level, c);
		if (be != null) {
			be.clearContent();
			level.setBlock(be.getBlockPos(), Blocks.AIR.defaultBlockState(), 3);
		}
	}
}
