package com.devilsden.dev.gametest;

import java.util.List;

import com.devilsden.criaturas.DevilsDenCriaturas;
import com.devilsden.criaturas.goals.abrigo.LuzesQueApagam;
import com.devilsden.criaturas.goals.abrigo.MarcaDoPosto;
import com.devilsden.criaturas.goals.abrigo.RelogiosDoChunk;
import com.devilsden.criaturas.goals.abrigo.TesteDasLuzes;
import com.devilsden.criaturas.lampiao.BlocoDoLampiao;
import com.devilsden.criaturas.lampiao.Lampiao;
import com.devilsden.criaturas.lampiao.TempoDoLampiao;
import com.devilsden.criaturas.noite.LugarDeNascer;
import com.devilsden.criaturas.percepcao.Percepcao;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * O LAMPIÃO (o Topo do Nether, etapa 3, 02/12/2026; a especificação, 7.1; a família dev-gt-e3): o item põe com o tempo dele (o relógio
 * exato, sem o sorteio da tocha); a chama baixa na janela (a luz 11); o apagar no tempo (no chão e pendurado, a luz 0, o relógio fora); o
 * reacender com a tocha comum e a das almas (a tocha não se gasta e não vai ao bloco ao lado; o relógio volta cheio); sem tocha nada muda;
 * o quebrado guarda o tempo (pelo {@code Level.destroyBlock(pos, true)}, o loot, e pelo jogador em sobrevivência); o do {@code setBlock}
 * volta cheio, sem etiqueta; a chuva não apaga; a luz na mão para os pesadelos (15 aceso, 0 apagado, nas duas mãos); o pilar leva o
 * relógio; a forma é nossa (difere da lanterna do jogo). Cada teste num lote próprio ({@code e3_*}), no molde do {@code GameTestsTochas}:
 * o relógio de verdade se ajusta pelo {@code LuzesQueApagam.definirResto}; o pulso (2 s), a janela e o apagar são os do jogo.
 * <p>
 * ⚑ O {@code GameTestHelper.destroyBlock} NÃO solta o item (o drop false, {@code GameTestHelper.java:260-262}): a quebra com o loot é o
 * {@code getLevel().destroyBlock(abs, true)} (a correção do crítico), e os testes conferem que caiu EXATAMENTE 1 item.
 * <p>
 * ⚑ Nenhum teste deixa um lampião aceso (a revisão de 02/12/2026): o que acende tira o bloco e o relógio no fim ({@link #tirarTudo}). A
 * luz 15 de um teste chega a 12 blocos, e o trem põe os lotes lado a lado sem limpar a área entre eles (o {@code GameTestBatchRunner}): a
 * 1ª rodada leu a luz 7 do vizinho no apagaNoTempo, e os GameTestsSusto e a medida do fogo dos GameTestsTochas pedem o escuro.
 */
public class GameTestsE3 implements FabricGameTest {
	// ---------------------------------------------------------------- os ajudantes

	/** Põe a pilha pelo jogador ({@code useOn}: o {@code BlockItem.place}, o caminho do {@code setPlacedBy}), clicando a face do apoio. */
	static BlockPos porComAPilha(GameTestHelper a, ServerPlayer p, ItemStack pilha, BlockPos apoioRelativo, Direction face) {
		BlockPos apoio = a.absolutePos(apoioRelativo);
		p.setItemInHand(InteractionHand.MAIN_HAND, pilha);
		p.setXRot(face == Direction.UP ? 90.0F : face == Direction.DOWN ? -90.0F : 0.0F);
		Vec3 ponto = Vec3.atCenterOf(apoio).add(face.getStepX() * 0.5, face.getStepY() * 0.5, face.getStepZ() * 0.5);
		InteractionResult r = pilha.useOn(new UseOnContext(p, InteractionHand.MAIN_HAND, new BlockHitResult(ponto, face, apoio, false)));
		a.assertTrue(r.consumesAction(), "o lampião não foi posto: " + r);
		return apoio.relative(face);
	}

	static ItemStack lampiao(int tempoAceso) {
		ItemStack s = new ItemStack(Lampiao.ITEM);
		TempoDoLampiao.gravar(s, tempoAceso);
		return s;
	}

	/** Os itens no chão perto de {@code pos} que são {@code item} (as pilhas, não a soma). */
	static List<ItemEntity> noChao(ServerLevel level, BlockPos pos, net.minecraft.world.item.Item item) {
		return level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(1.5), e -> e.getItem().is(item));
	}

	static void limpar(ServerLevel level, BlockPos pos) {
		level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(3.0)).forEach(ItemEntity::discard);
	}

	/** O fim do teste que acendeu: cada lugar vira ar e perde o relógio (nenhuma luz sobra para o teste vizinho). */
	static void tirarTudo(ServerLevel level, BlockPos... lugares) {
		for (BlockPos p : lugares) {
			LuzesQueApagam.tirar(level, p);
			level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
		}
	}

	/** O lampião aceso posto por {@code setBlock} em {@code rel}, com o relógio cheio pelo {@code darRelogio} (o mesmo do pôr pelo item). */
	static BlockPos acesoComRelogio(GameTestHelper a, BlockPos rel, boolean pendurado) {
		ServerLevel level = a.getLevel();
		BlockPos p = a.absolutePos(rel);
		BlockState s = Lampiao.LAMPIAO.defaultBlockState().setValue(LanternBlock.HANGING, pendurado);
		level.setBlockAndUpdate(p, s);
		a.assertTrue(LuzesQueApagam.darRelogio(level, p, s, Lampiao.DURACAO), "o lampião não ganhou o relógio em " + p.toShortString());
		return p;
	}

	// ---------------------------------------------------------------- 1. o item põe com o tempo

	/** O jogador em sobrevivência põe o lampião com {@code tempo_aceso} 6.000: o relógio tem o resto 30.000 EXATO, um só, e o item se gasta. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "e3_item", timeoutTicks = 100)
	public void oItemPoeComOTempo(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		GameTestsTochas.tempoLimpo(level);
		GameTestsTochas.chao(a);
		ServerPlayer p = GameTestsV0.jogadorEmSobrevivencia(a);
		BlockPos perto = a.absolutePos(new BlockPos(1, 1, 1));
		p.moveTo(perto.getX() + 0.5, perto.getY(), perto.getZ() + 0.5, 0.0F, 0.0F);
		ItemStack pilha = lampiao(6000);
		pilha.setCount(2);
		BlockPos posto = porComAPilha(a, p, pilha, new BlockPos(4, 0, 4), Direction.UP);
		a.assertTrue(level.getBlockState(posto).is(Lampiao.LAMPIAO), "o lampião não está lá: " + level.getBlockState(posto));
		RelogiosDoChunk.Relogio r = LuzesQueApagam.relogio(level, posto);
		a.assertTrue(r != null && r.resto() == Lampiao.DURACAO - 6000, "o relógio: " + (r == null ? "nenhum" : r.resto()) + " (pede 30000)");
		a.assertTrue(r.baixa() >= Lampiao.JANELA_MIN && r.baixa() <= Lampiao.JANELA_MAX, "a janela do lampião: " + r.baixa());
		a.assertTrue(LuzesQueApagam.comRelogioPerto(level, posto, 8).size() == 1, "mais de um relógio (o sorteio da tocha também?)");
		a.assertTrue(pilha.getCount() == 1, "o item não se gastou no pôr: " + pilha.getCount());
		a.assertTrue(MarcaDoPosto.posto(level, posto), "o lampião posto não ficou marcado como posto");
		a.assertTrue(!level.getBlockState(posto).getValue(BlocoDoLampiao.BAIXA), "o lampião com 30.000 de resto nasceu com a chama baixa");
		GameTestsV0.remover(a, p);
		tirarTudo(level, posto);
		a.succeed();
	}

	// ---------------------------------------------------------------- 1b. o item no fim põe já com a chama baixa

	/**
	 * O item com o resto 100 (o {@code tempo_aceso} DURACAO − 100, abaixo da menor janela): o lampião posto JÁ tem a chama baixa (a luz 11) e
	 * a luz do lugar nunca passa de 11 (a revisão de 02/12/2026: antes, a luz 15 por até 2 s, até o 1º pulso). Os pulsos seguintes o apagam.
	 * <p>
	 * ⚑ DENTRO DE UMA CAIXA FECHADA DE PEDRA ({@link #caixaFechada}): a asserção lê a luz do lugar e pede o 11 EXATO, e a luz de fora (o farol
	 * de um teste vizinho, o lampião de outro) entra nessa conta, como no {@link #apagaNoTempo}; e a luz 11 do nosso não sai para o vizinho.
	 * As fontes em volta, antes da caixa, seguem no log {@code [e3_item_baixa]}.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "e3_item_baixa", timeoutTicks = 300)
	public void oItemNoFimPoeComAChamaBaixa(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		GameTestsTochas.tempoLimpo(level);
		GameTestsTochas.chao(a);
		BlockPos centro = a.absolutePos(new BlockPos(4, 1, 4));
		DevilsDenCriaturas.LOGGER.info("[e3_item_baixa] as fontes de luz até 15 blocos do lugar {}, antes da caixa: {}", centro.toShortString(),
				fontesDeLuz(level, centro, 15));
		caixaFechada(a);
		ServerPlayer p = GameTestsV0.jogadorEmSobrevivencia(a);
		BlockPos perto = a.absolutePos(new BlockPos(1, 1, 1));
		p.moveTo(perto.getX() + 0.5, perto.getY(), perto.getZ() + 0.5, 0.0F, 0.0F);
		BlockPos posto = porComAPilha(a, p, lampiao(Lampiao.DURACAO - 100), new BlockPos(4, 0, 4), Direction.UP);
		BlockState s = level.getBlockState(posto);
		a.assertTrue(s.is(Lampiao.LAMPIAO) && s.getValue(BlocoDoLampiao.BAIXA), "o lampião no fim nasceu com a chama inteira: " + s);
		a.assertTrue(s.getLightEmission() == Lampiao.LUZ_DA_BAIXA, "a luz do que nasceu: " + s.getLightEmission());
		RelogiosDoChunk.Relogio r = LuzesQueApagam.relogio(level, posto);
		a.assertTrue(r != null && r.resto() == 100, "o relógio: " + (r == null ? "nenhum" : r.resto()) + " (pede 100)");
		GameTestsV0.remover(a, p);
		int[] maior = {0};
		a.startSequence()
				.thenExecuteFor(60, () -> maior[0] = Math.max(maior[0], level.getBrightness(LightLayer.BLOCK, posto)))
				.thenExecute(() -> a.assertTrue(maior[0] == Lampiao.LUZ_DA_BAIXA, "a luz do lugar nos 3 primeiros segundos: " + maior[0]
						+ " (pede 11, nunca 15)"))
				.thenWaitUntil(() -> a.assertTrue(level.getBlockState(posto).is(Lampiao.LAMPIAO_APAGADO), "não apagou: " + level.getBlockState(
						posto)))
				.thenExecute(() -> tirarTudo(level, posto))
				.thenSucceed();
	}

	// ---------------------------------------------------------------- 2. a chama baixa na janela

	/** Com o resto na janela + 40, em até 2 pulsos o estado vira {@code baixa=true} e a luz 11; o bloco é o mesmo, o relógio segue. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "e3_baixa", timeoutTicks = 200)
	public void aChamaBaixaNaJanela(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		GameTestsTochas.tempoLimpo(level);
		GameTestsTochas.chao(a);
		BlockPos p = acesoComRelogio(a, new BlockPos(4, 1, 4), false);
		RelogiosDoChunk.Relogio r = LuzesQueApagam.relogio(level, p);
		LuzesQueApagam.definirResto(level, p, r.baixa() + 40);
		a.assertTrue(level.getBlockState(p).getLightEmission() == Lampiao.LUZ, "a luz do aceso: " + level.getBlockState(p).getLightEmission());
		a.succeedWhen(() -> {
			BlockState s = level.getBlockState(p);
			a.assertTrue(s.is(Lampiao.LAMPIAO) && s.getValue(BlocoDoLampiao.BAIXA), "a chama não baixou: " + s);
			a.assertTrue(s.getLightEmission() == Lampiao.LUZ_DA_BAIXA, "a luz da chama baixa: " + s.getLightEmission());
			a.assertTrue(LuzesQueApagam.relogio(level, p) != null, "o relógio saiu na chama baixa");
			tirarTudo(level, p);
		});
	}

	// ---------------------------------------------------------------- 3. apaga no tempo

	/**
	 * Com o resto 40, no chão e pendurado: em até 80 tiques o lampião apagado, a luz 0, o pendurado mantido, o relógio fora. E a LUZ DO
	 * LUGAR (o motor de luz do mundo, não só a emissão do estado): acesa, 15 no do chão; apagado, volta à luz que o lugar tinha antes do
	 * lampião (0 com os vizinhos limpos; a revisão de 02/12/2026 devolveu a prova, que a 1ª rodada tirou por ler o lampião de outro teste).
	 * <p>
	 * ⚑ DENTRO DE UMA CAIXA FECHADA DE PEDRA ({@link #caixaFechada}), como o {@link #oAcesoEFogoEOApagadoNao}: no servidor de testes do trem
	 * do 41º expresso (03/12/2026, 262 testes) falhou com "a luz do lugar não caiu ao apagar: 7 (antes do lampião, 3)", e no do 40º passou
	 * com o antes 7 e o apagado 7: a luz do lugar vinha de FORA do teste (a ordem dos lotes muda com os testes novos, e com ela a
	 * vizinhança; as fontes em volta seguem no log {@code [e3_apaga]}, no começo e no fim). Com a caixa, o lugar espera ficar escuro (a luz
	 * de fora sai), o "antes" é lido aí e os lampiões são postos depois; a asserção é a mesma (o apagado volta à luz de antes).
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "e3_apaga", timeoutTicks = 200)
	public void apagaNoTempo(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		GameTestsTochas.tempoLimpo(level);
		GameTestsTochas.chao(a);
		BlockPos lugar = a.absolutePos(new BlockPos(2, 1, 2));
		DevilsDenCriaturas.LOGGER.info("[e3_apaga] as fontes de luz até 15 blocos do lugar {}, antes da caixa (a luz de bloco ali {}): {}",
				lugar.toShortString(), level.getBrightness(LightLayer.BLOCK, lugar), fontesDeLuz(level, lugar, 15));
		caixaFechada(a);
		a.setBlock(new BlockPos(6, 4, 6), Blocks.STONE.defaultBlockState());
		int[] antes = {-1};
		int[] acesa = {-1};
		BlockPos[] chao = new BlockPos[1];
		BlockPos[] pendurado = new BlockPos[1];
		a.startSequence()
				.thenWaitUntil(() -> a.assertTrue(level.getBrightness(LightLayer.BLOCK, lugar) == 0, "a luz de fora ainda chega dentro da caixa: "
						+ level.getBrightness(LightLayer.BLOCK, lugar)))
				.thenExecute(() -> {
					antes[0] = level.getBrightness(LightLayer.BLOCK, lugar);
					chao[0] = acesoComRelogio(a, new BlockPos(2, 1, 2), false);
					pendurado[0] = acesoComRelogio(a, new BlockPos(6, 3, 6), true);
					for (BlockPos p : List.of(chao[0], pendurado[0])) {
						LuzesQueApagam.definirResto(level, p, 40);
					}
				})
				.thenExecuteAfter(10, () -> acesa[0] = level.getBrightness(LightLayer.BLOCK, chao[0]))
				.thenWaitUntil(() -> {
					BlockState c = level.getBlockState(chao[0]);
					BlockState pe = level.getBlockState(pendurado[0]);
					a.assertTrue(c.is(Lampiao.LAMPIAO_APAGADO) && !c.getValue(LanternBlock.HANGING), "o do chão: " + c);
					a.assertTrue(pe.is(Lampiao.LAMPIAO_APAGADO) && pe.getValue(LanternBlock.HANGING), "o pendurado: " + pe);
					a.assertTrue(c.getLightEmission() == 0 && pe.getLightEmission() == 0, "o apagado ainda dá luz");
					a.assertTrue(LuzesQueApagam.relogio(level, chao[0]) == null && LuzesQueApagam.relogio(level, pendurado[0]) == null,
							"o relógio ficou no apagado");
					a.assertTrue(acesa[0] == Lampiao.LUZ, "a luz do lugar com o lampião aceso: " + acesa[0] + " (pede 15)");
					int depois = level.getBrightness(LightLayer.BLOCK, chao[0]);
					a.assertTrue(depois <= antes[0], "a luz do lugar não caiu ao apagar: " + depois + " (antes do lampião, " + antes[0] + ")");
				})
				.thenExecute(() -> DevilsDenCriaturas.LOGGER.info(
						"[medida] e3 apagaNoTempo: a luz de bloco no lugar antes {}, aceso {}, apagado {}; [e3_apaga] as fontes até 15 blocos no fim: {}",
						antes[0], acesa[0], level.getBrightness(LightLayer.BLOCK, chao[0]), fontesDeLuz(level, lugar, 15)))
				.thenSucceed();
	}

	// ---------------------------------------------------------------- 4. reacende com a tocha

	/**
	 * O clique direito com a tocha na mão no apagado (o {@code useBlock}: o {@code use} do bloco; se não consumir, o {@code useOn} da tocha,
	 * que a poria ao lado): vira o aceso com o resto 36.000, a tocha segue na mão com a mesma contagem e nenhuma tocha nos 6 vizinhos. O mesmo
	 * com a das almas, no pendurado.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "e3_reacende", timeoutTicks = 100)
	public void reacendeComATocha(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		GameTestsTochas.tempoLimpo(level);
		GameTestsTochas.chao(a);
		a.setBlock(new BlockPos(6, 4, 6), Blocks.STONE.defaultBlockState());
		BlockPos chaoRel = new BlockPos(2, 1, 2);
		BlockPos pendRel = new BlockPos(6, 3, 6);
		a.setBlock(chaoRel, Lampiao.LAMPIAO_APAGADO.defaultBlockState());
		a.setBlock(pendRel, Lampiao.LAMPIAO_APAGADO.defaultBlockState().setValue(LanternBlock.HANGING, true));
		ServerPlayer p = GameTestsV0.jogadorEmSobrevivencia(a);
		BlockPos perto = a.absolutePos(new BlockPos(4, 1, 4));
		p.moveTo(perto.getX() + 0.5, perto.getY(), perto.getZ() + 0.5, 0.0F, 0.0F);
		for (Object[] caso : new Object[][] {{chaoRel, Items.TORCH, false}, {pendRel, Items.SOUL_TORCH, true}}) {
			BlockPos rel = (BlockPos) caso[0];
			BlockPos abs = a.absolutePos(rel);
			p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack((net.minecraft.world.item.Item) caso[1], 4));
			a.useBlock(rel, p);
			BlockState s = level.getBlockState(abs);
			a.assertTrue(s.is(Lampiao.LAMPIAO) && !s.getValue(BlocoDoLampiao.BAIXA) && s.getValue(LanternBlock.HANGING) == (Boolean) caso[2],
					"não reacendeu com " + caso[1] + ": " + s);
			RelogiosDoChunk.Relogio r = LuzesQueApagam.relogio(level, abs);
			a.assertTrue(r != null && r.resto() == Lampiao.DURACAO, "o relógio do reaceso: " + (r == null ? "nenhum" : r.resto()));
			ItemStack mao = p.getItemInHand(InteractionHand.MAIN_HAND);
			a.assertTrue(mao.is((net.minecraft.world.item.Item) caso[1]) && mao.getCount() == 4, "a tocha se gastou: " + mao);
			for (Direction d : Direction.values()) {
				Block v = level.getBlockState(abs.relative(d)).getBlock();
				a.assertTrue(v != Blocks.TORCH && v != Blocks.WALL_TORCH && v != Blocks.SOUL_TORCH && v != Blocks.SOUL_WALL_TORCH,
						"a tocha foi posta ao lado (" + d + ")");
			}
		}
		GameTestsV0.remover(a, p);
		tirarTudo(level, a.absolutePos(chaoRel), a.absolutePos(pendRel));
		a.succeed();
	}

	// ---------------------------------------------------------------- 5. sem tocha, nada

	/** Com a mão vazia e com o graveto, o apagado segue apagado (e nenhum relógio). */
	@GameTest(template = EMPTY_STRUCTURE, batch = "e3_sem_tocha", timeoutTicks = 100)
	public void naoReacendeSemTocha(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		GameTestsTochas.tempoLimpo(level);
		GameTestsTochas.chao(a);
		BlockPos rel = new BlockPos(4, 1, 4);
		a.setBlock(rel, Lampiao.LAMPIAO_APAGADO.defaultBlockState());
		ServerPlayer p = GameTestsV0.jogadorEmSobrevivencia(a);
		BlockPos perto = a.absolutePos(new BlockPos(1, 1, 1));
		p.moveTo(perto.getX() + 0.5, perto.getY(), perto.getZ() + 0.5, 0.0F, 0.0F);
		for (ItemStack na : List.of(ItemStack.EMPTY, new ItemStack(Items.STICK))) {
			p.setItemInHand(InteractionHand.MAIN_HAND, na);
			a.useBlock(rel, p);
			a.assertTrue(level.getBlockState(a.absolutePos(rel)).is(Lampiao.LAMPIAO_APAGADO), "mudou com " + na + ": " + level.getBlockState(a
					.absolutePos(rel)));
		}
		a.assertTrue(LuzesQueApagam.relogio(level, a.absolutePos(rel)) == null, "ganhou relógio sem tocha");
		GameTestsV0.remover(a, p);
		a.succeed();
	}

	// ---------------------------------------------------------------- 6. o quebrado guarda o tempo

	/**
	 * Com o resto 20.000: o {@code destroyBlock(pos, true)} do mundo dá EXATAMENTE 1 lampião com {@code tempo_aceso} 16.000; o jogador em
	 * sobrevivência quebrando outro (o resto 30.000) leva 6.000. O relógio dos dois sai no pulso seguinte.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "e3_quebrado", timeoutTicks = 200)
	public void quebradoGuardaOTempo(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		GameTestsTochas.tempoLimpo(level);
		GameTestsTochas.chao(a);
		BlockPos um = acesoComRelogio(a, new BlockPos(2, 1, 2), false);
		BlockPos outro = acesoComRelogio(a, new BlockPos(6, 1, 6), false);
		LuzesQueApagam.definirResto(level, um, 20_000);
		LuzesQueApagam.definirResto(level, outro, 30_000);
		limpar(level, um);
		limpar(level, outro);
		level.destroyBlock(um, true);
		List<ItemEntity> caiu = noChao(level, um, Lampiao.ITEM);
		a.assertTrue(caiu.size() == 1 && caiu.get(0).getItem().getCount() == 1, "caíram " + caiu.size() + " pilhas de lampião (pede 1)");
		int t = TempoDoLampiao.tempoAceso(caiu.get(0).getItem().getTag());
		a.assertTrue(Math.abs(t - 16_000) <= 40, "o tempo no item: " + t + " (pede 16000 ± 40)");
		ServerPlayer p = GameTestsV0.jogadorEmSobrevivencia(a);
		BlockPos perto = a.absolutePos(new BlockPos(5, 1, 5));
		p.moveTo(perto.getX() + 0.5, perto.getY(), perto.getZ() + 0.5, 0.0F, 0.0F);
		p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
		a.assertTrue(p.gameMode.destroyBlock(outro), "o jogador não quebrou o lampião");
		List<ItemEntity> caiu2 = noChao(level, outro, Lampiao.ITEM);
		a.assertTrue(caiu2.size() == 1, "pela mão do jogador caíram " + caiu2.size() + " pilhas (pede 1: quebra na mão e volta inteiro)");
		int t2 = TempoDoLampiao.tempoAceso(caiu2.get(0).getItem().getTag());
		a.assertTrue(Math.abs(t2 - 6_000) <= 40, "o tempo no item quebrado pelo jogador: " + t2 + " (pede 6000 ± 40)");
		a.runAfterDelay(60, () -> {
			a.assertTrue(LuzesQueApagam.relogio(level, um) == null && LuzesQueApagam.relogio(level, outro) == null, "o relógio ficou depois do pulso");
			limpar(level, um);
			limpar(level, outro);
			GameTestsV0.remover(a, p);
			a.succeed();
		});
	}

	// ---------------------------------------------------------------- 7. o do setBlock volta cheio

	/** Sem relógio (o {@code setBlock}), a quebra dá EXATAMENTE 1 lampião, sem etiqueta (cheio); o apagado dá o apagado. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "e3_setblock", timeoutTicks = 100)
	public void doSetblockVoltaCheio(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		GameTestsTochas.tempoLimpo(level);
		GameTestsTochas.chao(a);
		BlockPos p = a.absolutePos(new BlockPos(2, 1, 2));
		BlockPos q = a.absolutePos(new BlockPos(6, 1, 6));
		level.setBlockAndUpdate(p, Lampiao.LAMPIAO.defaultBlockState());
		level.setBlockAndUpdate(q, Lampiao.LAMPIAO_APAGADO.defaultBlockState());
		a.assertTrue(LuzesQueApagam.relogio(level, p) == null, "o lampião do setBlock ganhou relógio");
		limpar(level, p);
		limpar(level, q);
		level.destroyBlock(p, true);
		level.destroyBlock(q, true);
		List<ItemEntity> caiu = noChao(level, p, Lampiao.ITEM);
		a.assertTrue(caiu.size() == 1 && caiu.get(0).getItem().getCount() == 1, "caíram " + caiu.size() + " pilhas de lampião (pede 1)");
		a.assertTrue(caiu.get(0).getItem().getTag() == null, "o do setBlock voltou com etiqueta: " + caiu.get(0).getItem().getTag());
		List<ItemEntity> apagado = noChao(level, q, Lampiao.ITEM_APAGADO);
		a.assertTrue(apagado.size() == 1 && noChao(level, q, Lampiao.ITEM).isEmpty(), "o apagado: " + apagado.size() + " pilha(s)");
		limpar(level, p);
		limpar(level, q);
		a.succeed();
	}

	// ---------------------------------------------------------------- 8. a chuva não apaga

	/**
	 * Exposto, com chuva por 400 tiques (20 pulsos; a tocha exposta apaga em ~5 s): segue aceso. O controle: chove no bloco de CIMA (o
	 * lampião tem colisão e sobe o heightmap MOTION_BLOCKING: o {@code isRainingAt} do próprio lugar dele é sempre falso; a 1ª rodada,
	 * 02/12/2026, falhou no controle por isso). A coluna acima se limpa (a copa da Floresta Morta tiraria o céu).
	 * <p>
	 * ⚑ ESTE TESTE NÃO PROVA A DECISÃO 6 (a revisão de 02/12/2026): como o {@code pulso} pergunta o {@code isRainingAt(pos)} do próprio
	 * lugar, que é sempre falso para o lampião, ele seguiria aceso mesmo com o {@code Tipo.LAMPIAO(true)}. O lampião bloqueia o próprio céu:
	 * a chuva não chegaria a ele de qualquer jeito. Quem guarda a escolha é o {@code LuzesQueApagamTest} ({@code !LAMPIAO.apagaNaChuva});
	 * aqui só se confere que ele segue aceso, com o relógio correndo, debaixo da chuva de verdade.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "e3_chuva", timeoutTicks = 600)
	public void aChuvaNaoApaga(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		GameTestsTochas.chao(a);
		BlockPos p = acesoComRelogio(a, new BlockPos(4, 1, 4), false);
		for (BlockPos q = p.above(); q.getY() < level.getMaxBuildHeight(); q = q.above()) {
			if (!level.getBlockState(q).isAir()) {
				level.setBlockAndUpdate(q, Blocks.AIR.defaultBlockState());
			}
		}
		level.setWeatherParameters(0, 6000, true, false);
		a.runAfterDelay(400, () -> {
			a.assertTrue(level.isRainingAt(p.above()), "o mundo do teste não chove em cima do lampião (o bioma " + level.getBiome(p).unwrapKey().map(k -> k
					.location().toString()).orElse("?") + ")");
			BlockState s = level.getBlockState(p);
			a.assertTrue(s.is(Lampiao.LAMPIAO), "o lampião apagou na chuva: " + s);
			RelogiosDoChunk.Relogio r = LuzesQueApagam.relogio(level, p);
			a.assertTrue(r != null && r.resto() < Lampiao.DURACAO, "o relógio não correu na chuva: " + (r == null ? "nenhum" : r.resto()));
			GameTestsTochas.tempoLimpo(level);
			tirarTudo(level, p);
			a.succeed();
		});
	}

	// ---------------------------------------------------------------- 9. a luz na mão para os pesadelos

	/** A {@code Percepcao.luzNaMao}: 15 com o lampião aceso (cheio ou gasto), na principal ou na secundária; 0 com o apagado. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "e3_mao", timeoutTicks = 40)
	public void aLuzNaMao(GameTestHelper a) {
		Player p = a.makeMockPlayer();
		p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Lampiao.ITEM));
		a.assertTrue(Percepcao.luzNaMao(p) == Lampiao.LUZ, "o aceso cheio na mão: " + Percepcao.luzNaMao(p));
		p.setItemInHand(InteractionHand.MAIN_HAND, lampiao(30_000));
		a.assertTrue(Percepcao.luzNaMao(p) == Lampiao.LUZ, "o aceso gasto na mão: " + Percepcao.luzNaMao(p));
		p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
		p.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Lampiao.ITEM));
		a.assertTrue(Percepcao.luzNaMao(p) == Lampiao.LUZ, "o aceso na secundária: " + Percepcao.luzNaMao(p));
		p.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Lampiao.ITEM_APAGADO));
		a.assertTrue(Percepcao.luzNaMao(p) == 0, "o apagado na secundária: " + Percepcao.luzNaMao(p));
		p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Lampiao.ITEM_APAGADO));
		a.assertTrue(Percepcao.luzNaMao(p) == 0 && !Percepcao.temLuzNaMao(p), "o apagado na principal: " + Percepcao.luzNaMao(p));
		a.assertTrue(Block.byItem(Lampiao.ITEM) == Lampiao.LAMPIAO && Lampiao.LAMPIAO.asItem() == Lampiao.ITEM, "o item e o bloco não se ligam");
		a.succeed();
	}

	// ---------------------------------------------------------------- 10. o pilar leva o relógio

	/** O lampião posto pelo jogador no topo de uma coluna posta: roída a base, a coluna desce e o lampião desce com o relógio (o resto). */
	@GameTest(template = EMPTY_STRUCTURE, batch = "e3_pilar", timeoutTicks = 300)
	public void oPilarLevaORelogio(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		GameTestsTochas.tempoLimpo(level);
		GameTestsTochas.chao(a);
		for (int y = 1; y <= 4; y++) {
			BlockPos q = a.absolutePos(new BlockPos(4, y, 4));
			level.setBlockAndUpdate(q, Blocks.DIRT.defaultBlockState());
			MarcaDoPosto.marcar(level, q, Blocks.DIRT);
		}
		ServerPlayer p = GameTestsTochas.jogadorQuePoe(a);
		BlockPos antes = porComAPilha(a, p, new ItemStack(Lampiao.ITEM), new BlockPos(4, 4, 4), Direction.UP);
		a.assertTrue(level.getBlockState(antes).is(Lampiao.LAMPIAO), "o lampião não foi posto no topo: " + level.getBlockState(antes));
		LuzesQueApagam.definirResto(level, antes, 2000);
		a.assertTrue(TesteDasLuzes.afundar(level, a.absolutePos(new BlockPos(4, 1, 4))), "a coluna não desceu");
		BlockPos depois = antes.below();
		a.assertTrue(level.getBlockState(depois).is(Lampiao.LAMPIAO), "o lampião não desceu com a coluna: " + level.getBlockState(depois));
		RelogiosDoChunk.Relogio r = LuzesQueApagam.relogio(level, depois);
		a.assertTrue(r != null && r.resto() == 2000, "o relógio não desceu: " + (r == null ? "nenhum" : r.resto()));
		a.assertTrue(LuzesQueApagam.relogio(level, antes) == null, "o relógio ficou no lugar de antes");
		LuzesQueApagam.definirResto(level, depois, 30);
		a.succeedWhen(() -> {
			a.assertTrue(level.getBlockState(depois).is(Lampiao.LAMPIAO_APAGADO), "o lampião que desceu não apagou lá (o pulso): " + level
					.getBlockState(depois));
			GameTestsTochas.tirar(a, p);
		});
	}

	// ---------------------------------------------------------------- 10b. o aceso é fogo para os pesadelos

	/**
	 * O lampião aceso conta como FOGO na encenação e no nascer (o {@code LuzesQueApagam.chamaAcesa} com o {@code Tipo.LAMPIAO}: o
	 * {@code LugarDeNascer.ehFogo} e o {@code pertoDoFogo}, que a {@code Encenacao} e o {@code LugarDeNascer} usam): a chama inteira e a baixa
	 * são fogo, o apagado não (a revisão de 02/12/2026: nada cobria essa troca). O {@code pertoDoFogo} a 3 blocos de cada um, um de cada vez
	 * no mesmo lugar (a luz de um não engana o outro).
	 * <p>
	 * ⚑ DENTRO DE UMA CAIXA FECHADA DE PEDRA ({@link #caixaFechada}): a 2ª rodada no cliente (02/12/2026 22:55) falhou no apagado com a luz 6
	 * no pé. A fonte, medida na 3ª (23:06, o log {@code [e3_fogo]}): o FAROL (o {@code minecraft:beacon}, a luz 15) que o
	 * {@code ReportGameListener.spawnBeacon} põe em (−1, −1, −1) do bloco de estrutura de cada teste que termina; o do teste anterior do
	 * roteiro (o {@code oBlocoComOModeloNosso}, no mesmo lugar) ficou a 12 blocos do pé novo, e a 9 do pé de antes (o 1, 1, 4): 15 − 9 = 6.
	 * Com o chão, as 4 paredes e o teto de pedra, nenhuma luz de fora chega ao pé, a caixa do {@code pertoDoFogo} (±4 do pé) é toda nossa,
	 * e a luz do lampião não sai para o teste vizinho. A asserção é a mesma (o apagado: nem fogo, nem luz). As fontes de luz em volta,
	 * antes da caixa, seguem no log.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "e3_fogo", timeoutTicks = 200)
	public void oAcesoEFogoEOApagadoNao(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		GameTestsTochas.tempoLimpo(level);
		GameTestsTochas.chao(a);
		BlockState inteira = Lampiao.LAMPIAO.defaultBlockState();
		BlockState baixa = inteira.setValue(BlocoDoLampiao.BAIXA, true);
		BlockState apagado = Lampiao.LAMPIAO_APAGADO.defaultBlockState();
		a.assertTrue(LugarDeNascer.ehFogo(inteira), "o aceso não é fogo");
		a.assertTrue(LugarDeNascer.ehFogo(baixa), "a chama baixa não é fogo");
		a.assertTrue(!LugarDeNascer.ehFogo(apagado), "o apagado é fogo");
		BlockPos pe = a.absolutePos(new BlockPos(4, 1, 4));
		BlockPos lugar = a.absolutePos(new BlockPos(4, 1, 7));
		DevilsDenCriaturas.LOGGER.info("[e3_fogo] as fontes de luz até 15 blocos do pé {}, antes da caixa: {}", pe.toShortString(), fontesDeLuz(level,
				pe, 15));
		caixaFechada(a);
		a.startSequence()
				.thenExecute(() -> level.setBlockAndUpdate(lugar, inteira))
				.thenWaitUntil(() -> a.assertTrue(LugarDeNascer.pertoDoFogo(level, pe), "a 3 blocos do aceso, não está perto do fogo (a luz "
						+ level.getBrightness(LightLayer.BLOCK, pe) + ")"))
				.thenExecute(() -> level.setBlockAndUpdate(lugar, baixa))
				.thenWaitUntil(() -> a.assertTrue(LugarDeNascer.pertoDoFogo(level, pe), "a 3 blocos da chama baixa, não está perto do fogo"))
				.thenExecute(() -> level.setBlockAndUpdate(lugar, apagado))
				.thenWaitUntil(() -> a.assertTrue(!LugarDeNascer.pertoDoFogo(level, pe) && level.getBrightness(LightLayer.BLOCK, pe) == 0,
						"a 3 blocos do apagado, ainda perto do fogo (a luz " + level.getBrightness(LightLayer.BLOCK, pe) + ")"))
				.thenExecute(() -> tirarTudo(level, lugar))
				.thenSucceed();
	}

	/**
	 * A caixa fechada de pedra sobre o {@code chao} (x e z de 0 a 8): as paredes em x = 0, x = 8, z = 0 e z = 8 (y de 1 a 5) e o teto em
	 * y = 6. A luz de bloco não atravessa a pedra: o de dentro fica isolado do de fora, nos dois sentidos.
	 */
	static void caixaFechada(GameTestHelper a) {
		BlockState pedra = Blocks.STONE.defaultBlockState();
		for (int x = 0; x <= 8; x++) {
			for (int z = 0; z <= 8; z++) {
				a.setBlock(new BlockPos(x, 6, z), pedra);
				if (x == 0 || x == 8 || z == 0 || z == 8) {
					for (int y = 1; y <= 5; y++) {
						a.setBlock(new BlockPos(x, y, z), pedra);
					}
				}
			}
		}
	}

	/** Os blocos que emitem luz até {@code raio} de {@code centro} (o nome, o lugar e a distância), para o log. */
	static String fontesDeLuz(ServerLevel level, BlockPos centro, int raio) {
		StringBuilder sb = new StringBuilder();
		int n = 0;
		for (BlockPos q : BlockPos.betweenClosed(centro.offset(-raio, -raio, -raio), centro.offset(raio, raio, raio))) {
			if (!level.isLoaded(q)) {
				continue;
			}
			BlockState s = level.getBlockState(q);
			int luz = s.getLightEmission();
			if (luz > 0 && luz > centro.distManhattan(q)) {
				if (n++ < 12) {
					sb.append(sb.length() == 0 ? "" : "; ").append(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(s.getBlock()))
							.append(" (luz ").append(luz).append(") em ").append(q.toShortString()).append(", a ").append(centro.distManhattan(q))
							.append(" blocos");
				}
			}
		}
		return n == 0 ? "nenhuma" : n + ": " + sb;
	}

	// ---------------------------------------------------------------- 11. a forma é nossa

	/**
	 * A forma do lampião difere da lanterna do jogo, no chão e pendurado (a regra [[arte-texturas-e-modelos]]: nada da Mojang; o modelo e a
	 * textura conferem-se no lab/test_gera_tochas.py); o pendurado encosta no bloco de cima e o do chão no de baixo (nada flutuando).
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "e3_forma", timeoutTicks = 40)
	public void oBlocoComOModeloNosso(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		BlockPos o = a.absolutePos(new BlockPos(1, 1, 1));
		for (boolean pendurado : new boolean[] {false, true}) {
			BlockState nosso = Lampiao.LAMPIAO.defaultBlockState().setValue(LanternBlock.HANGING, pendurado);
			BlockState jogo = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, pendurado);
			VoxelShape fn = nosso.getShape(level, o, CollisionContext.empty());
			VoxelShape fj = jogo.getShape(level, o, CollisionContext.empty());
			a.assertTrue(Shapes.joinIsNotEmpty(fn, fj, BooleanOp.NOT_SAME), "a forma igual à da lanterna (pendurado " + pendurado + ")");
			VoxelShape fa = Lampiao.LAMPIAO_APAGADO.defaultBlockState().setValue(LanternBlock.HANGING, pendurado).getShape(level, o, CollisionContext
					.empty());
			a.assertTrue(!Shapes.joinIsNotEmpty(fn, fa, BooleanOp.NOT_SAME), "o apagado com outra forma (pendurado " + pendurado + ")");
			if (pendurado) {
				a.assertTrue(fn.max(Direction.Axis.Y) == 1.0, "o pendurado não encosta no bloco de cima: " + fn.max(Direction.Axis.Y));
			} else {
				a.assertTrue(fn.min(Direction.Axis.Y) == 0.0, "o do chão não encosta no chão: " + fn.min(Direction.Axis.Y));
			}
		}
		a.succeed();
	}
}
