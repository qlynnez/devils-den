package com.devilsden.dev.gametest;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

import com.devilsden.criaturas.blocos.BlocosDasLuzes;
import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.genoma.Marcas;
import com.devilsden.criaturas.goals.abrigo.FugirDoCalor;
import com.devilsden.criaturas.goals.abrigo.LuzesQueApagam;
import com.devilsden.criaturas.goals.abrigo.MarcaDoPosto;
import com.devilsden.criaturas.goals.abrigo.MetasDoAbrigo;
import com.devilsden.criaturas.goals.abrigo.RelogiosDoChunk;
import com.devilsden.criaturas.goals.abrigo.TesteDasLuzes;
import com.devilsden.criaturas.navegacao.CustosDoCaminho;
import com.devilsden.criaturas.noite.LugarDeNascer;
import com.devilsden.criaturas.noite.ParametrosDaNoite;
import com.devilsden.criaturas.noite.TesteDaEncenacao;
import com.devilsden.criaturas.noite.TesteDoDiretor;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * AS TOCHAS QUE APAGAM E A CENA NO FOGO (a J4 dos ajustes da Alpha, 26/11/2026; a lista-j4.md, C1; a família dev-gt-tochas): a luz posta pelo
 * JOGADOR (pelo item, o caminho do {@code BlockItem.place}) ganha o relógio e apaga no tempo, com a chama baixa antes; na chuva, a exposta
 * apaga e a coberta não; a arrancada e a queimada dão graveto, e a arrancada nos 3 s volta inteira; o pilar leva o relógio; a do
 * {@code setBlock} não ganha relógio; a lanterna e a abóbora queimam no tempo delas; a encenação nunca DENTRO do fogo; a encenada perto do
 * fogo recua do calor e não foge. O "a encenação na luz e perto do fogo serve" é o do {@code GameTestsV5} (o de 21/11, invertido).
 * <p>
 * Desde a revisão (28/11/2026), também: a encenada recua no raio da fogueira fora da caixa do +2 (a 5 na horizontal com o raio 6; 2 abaixo
 * dos pés), a lanterna e a abóbora pelo loot, a tocha nos pés e a medida da fração perto do fogo (as tochas em anel, a regra do diretor).
 * Cada teste num lote próprio ({@code j4_*}): o da chuva muda o tempo do mundo inteiro, e os da encenação usam o diretor. O relógio de verdade
 * (3 a 6 min) se encurta pelo {@code LuzesQueApagam.definirResto} depois de posta: o pulso (2 s), a janela e o apagar são os do jogo.
 */
public class GameTestsTochas implements FabricGameTest {
	// ---------------------------------------------------------------- os ajudantes

	/** O chão de pedra de 9 × 9 (o y 0) e o ar de 5 acima (o cliente de teste deixa ar embaixo da estrutura). */
	static void chao(GameTestHelper a) {
		for (int x = 0; x < 9; x++) {
			for (int z = 0; z < 9; z++) {
				a.setBlock(new BlockPos(x, 0, z), Blocks.STONE.defaultBlockState());
				for (int y = 1; y <= 5; y++) {
					a.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState());
				}
			}
		}
	}

	/**
	 * Põe o item pelo jogador (o {@code useOn}: o {@code BlockItem.place}, o caminho do relógio), clicando a face {@code face} do apoio, com o
	 * jogador olhando para ela. Devolve o lugar posto (absoluto).
	 */
	static BlockPos porPeloJogador(GameTestHelper a, ServerPlayer p, Item item, BlockPos apoioRelativo, Direction face) {
		BlockPos apoio = a.absolutePos(apoioRelativo);
		ItemStack pilha = new ItemStack(item);
		p.setItemInHand(InteractionHand.MAIN_HAND, pilha);
		if (face.getAxis().isHorizontal()) {
			p.setYRot(face.getOpposite().toYRot());
			p.setXRot(0.0F);
		} else {
			p.setXRot(face == Direction.UP ? 90.0F : -90.0F);
		}
		Vec3 ponto = Vec3.atCenterOf(apoio).add(face.getStepX() * 0.5, face.getStepY() * 0.5, face.getStepZ() * 0.5);
		InteractionResult r = pilha.useOn(new UseOnContext(p, InteractionHand.MAIN_HAND, new BlockHitResult(ponto, face, apoio, false)));
		a.assertTrue(r.consumesAction(), "o " + item + " não foi posto: " + r);
		return apoio.relative(face);
	}

	static ServerPlayer jogadorQuePoe(GameTestHelper a) {
		ServerPlayer p = a.makeMockServerPlayerInLevel();
		BlockPos perto = a.absolutePos(new BlockPos(1, 1, 1));
		p.moveTo(perto.getX() + 0.5, perto.getY(), perto.getZ() + 0.5, 0.0F, 0.0F);
		return p;
	}

	static void tirar(GameTestHelper a, ServerPlayer p) {
		a.getLevel().getServer().getPlayerList().remove(p);
	}

	static int itens(ServerLevel level, BlockPos pos, Item item) {
		int n = 0;
		for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(1.5), e -> e.getItem().is(item))) {
			n += e.getItem().getCount();
		}
		return n;
	}

	static void limparItens(ServerLevel level, BlockPos pos) {
		level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(3.0)).forEach(ItemEntity::discard);
	}

	static void tempoLimpo(ServerLevel level) {
		level.setWeatherParameters(12_000, 0, false, false);
	}

	// ---------------------------------------------------------------- a tocha posta apaga no tempo, com a chama baixa antes

	/**
	 * A tocha posta pelo jogador, no chão e na parede: ganha o relógio de 3 a 6 min; com o resto encurtado para 100 tiques, o 1º pulso (2 s) a
	 * baixa (a janela é de 20 a 40 s), com a face, e o 3º a apaga: a tocha queimada, no chão e na parede, com a marca do posto, sem o relógio.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "j4_tempo", timeoutTicks = 400)
	public void aTochaPostaApagaNoTempoComAChamaBaixaAntes(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		tempoLimpo(level);
		chao(a);
		a.setBlock(new BlockPos(5, 1, 6), Blocks.STONE.defaultBlockState());
		ServerPlayer p = jogadorQuePoe(a);
		BlockPos chao = porPeloJogador(a, p, Items.TORCH, new BlockPos(2, 0, 2), Direction.UP);
		BlockPos parede = porPeloJogador(a, p, Items.TORCH, new BlockPos(5, 1, 6), Direction.NORTH);
		a.assertTrue(level.getBlockState(chao).is(Blocks.TORCH), "a tocha do chão não está lá: " + level.getBlockState(chao));
		a.assertTrue(level.getBlockState(parede).is(Blocks.WALL_TORCH), "a tocha da parede não está lá: " + level.getBlockState(parede));
		for (BlockPos t : List.of(chao, parede)) {
			RelogiosDoChunk.Relogio r = LuzesQueApagam.relogio(level, t);
			a.assertTrue(r != null, "a tocha posta pelo jogador não ganhou o relógio em " + t.toShortString());
			a.assertTrue(r.resto() >= LuzesQueApagam.TOCHA_MIN && r.resto() <= LuzesQueApagam.TOCHA_MAX, "o relógio fora da faixa: " + r.resto());
			a.assertTrue(r.baixa() >= LuzesQueApagam.AVISO_MIN && r.baixa() <= LuzesQueApagam.AVISO_MAX, "a janela fora da faixa: " + r.baixa());
			LuzesQueApagam.definirResto(level, t, 100);
		}
		boolean[] viuBaixa = new boolean[2];
		a.onEachTick(() -> {
			viuBaixa[0] |= level.getBlockState(chao).is(BlocosDasLuzes.TOCHA_BAIXA);
			BlockState sp = level.getBlockState(parede);
			viuBaixa[1] |= sp.is(BlocosDasLuzes.TOCHA_BAIXA_PAREDE) && sp.getValue(WallTorchBlock.FACING) == Direction.NORTH;
		});
		a.succeedWhen(() -> {
			BlockState sc = level.getBlockState(chao);
			BlockState sp = level.getBlockState(parede);
			a.assertTrue(sc.is(BlocosDasLuzes.TOCHA_QUEIMADA), "a tocha do chão ainda não apagou: " + sc);
			a.assertTrue(sp.is(BlocosDasLuzes.TOCHA_QUEIMADA_PAREDE) && sp.getValue(WallTorchBlock.FACING) == Direction.NORTH,
					"a tocha da parede ainda não apagou (ou perdeu a face): " + sp);
			a.assertTrue(viuBaixa[0] && viuBaixa[1], "a chama não baixou antes de apagar: o chão " + viuBaixa[0] + ", a parede " + viuBaixa[1]);
			a.assertTrue(sc.getLightEmission() == 0 && sp.getLightEmission() == 0, "a queimada ainda dá luz");
			a.assertTrue(LuzesQueApagam.relogio(level, chao) == null && LuzesQueApagam.relogio(level, parede) == null, "o relógio ficou na queimada");
			a.assertTrue(MarcaDoPosto.posto(level, chao) && MarcaDoPosto.posto(level, parede), "a queimada perdeu a marca do posto");
			tirar(a, p);
		});
	}

	// ---------------------------------------------------------------- a chuva

	/**
	 * Na chuva, a tocha exposta (o céu à vista) apaga, e a coberta (um teto de pedra 2 blocos acima) não; a lanterna exposta não apaga na
	 * chuva. O relógio de todas é longo (o tempo não apaga nenhuma no teste). O controle: o mundo do teste chove ali (o {@code isRainingAt}).
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "j4_chuva", timeoutTicks = 1600)
	public void naChuvaAExpostaApagaEACobertaNao(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		chao(a);
		for (int x = 5; x <= 7; x++) {
			for (int z = 0; z <= 8; z++) {
				a.setBlock(new BlockPos(x, 3, z), Blocks.STONE.defaultBlockState());
			}
		}
		ServerPlayer p = jogadorQuePoe(a);
		List<BlockPos> expostas = new ArrayList<>();
		List<BlockPos> cobertas = new ArrayList<>();
		for (int z = 1; z <= 7; z += 3) {
			expostas.add(porPeloJogador(a, p, Items.TORCH, new BlockPos(1, 0, z), Direction.UP));
			cobertas.add(porPeloJogador(a, p, Items.TORCH, new BlockPos(6, 0, z), Direction.UP));
		}
		BlockPos lanterna = porPeloJogador(a, p, Items.LANTERN, new BlockPos(3, 0, 4), Direction.UP);
		for (BlockPos t : expostas) {
			LuzesQueApagam.definirResto(level, t, 6000);
		}
		for (BlockPos t : cobertas) {
			LuzesQueApagam.definirResto(level, t, 6000);
		}
		LuzesQueApagam.definirResto(level, lanterna, 6000);
		level.setWeatherParameters(0, 6000, true, false);
		a.succeedWhen(() -> {
			a.assertTrue(level.isRainingAt(expostas.get(0)), "o mundo do teste não chove na tocha exposta (o bioma " + level.getBiome(expostas.get(0))
					.unwrapKey().map(k -> k.location().toString()).orElse("?") + "; a chuva " + level.getRainLevel(1.0F) + ")");
			a.assertTrue(!level.isRainingAt(cobertas.get(0)), "a coberta está na chuva: o teto não cobre");
			for (BlockPos t : cobertas) {
				a.assertTrue(level.getBlockState(t).is(Blocks.TORCH), "a coberta apagou na chuva: " + t.toShortString() + " " + level.getBlockState(t));
			}
			a.assertTrue(level.getBlockState(lanterna).is(Blocks.LANTERN), "a lanterna apagou na chuva: " + level.getBlockState(lanterna));
			for (BlockPos t : expostas) {
				a.assertTrue(level.getBlockState(t).is(BlocosDasLuzes.TOCHA_QUEIMADA), "a exposta ainda acesa na chuva: " + t.toShortString());
			}
			tempoLimpo(level);
			tirar(a, p);
		});
	}

	// ---------------------------------------------------------------- o graveto e o perdão

	/**
	 * Pelo jogador em sobrevivência (o {@code destroyBlock} do jogo: o loot com a condição {@code luz_inteira}): a tocha acesa arrancada
	 * depois dos 3 s dá um graveto e nenhuma tocha; a arrancada logo depois de posta volta inteira; a queimada dá um graveto; a do
	 * {@code setBlock} (sem relógio, como a de antes desta versão) volta inteira.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "j4_graveto", timeoutTicks = 400)
	public void aArrancadaEAQueimadaDaoGravetoENosTresSegundosVoltaInteira(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		tempoLimpo(level);
		chao(a);
		ServerPlayer p = GameTestsV0.jogadorEmSobrevivencia(a);
		BlockPos perto = a.absolutePos(new BlockPos(4, 1, 4));
		p.moveTo(perto.getX() + 0.5, perto.getY(), perto.getZ() + 0.5, 0.0F, 0.0F);
		BlockPos velha = porPeloJogador(a, p, Items.TORCH, new BlockPos(0, 0, 0), Direction.UP);
		BlockPos queimada = porPeloJogador(a, p, Items.TORCH, new BlockPos(8, 0, 0), Direction.UP);
		LuzesQueApagam.definirResto(level, queimada, 10);
		BlockPos doSetBlock = a.absolutePos(new BlockPos(0, 1, 8));
		level.setBlockAndUpdate(doSetBlock, Blocks.TORCH.defaultBlockState());
		a.assertTrue(LuzesQueApagam.relogio(level, doSetBlock) == null, "a tocha do setBlock ganhou relógio");
		// a lanterna e a abóbora acesa (a revisão da J4: as tabelas delas sem prova): uma de cada arrancada logo, uma depois dos 3 s
		BlockPos lanternaVelha = porPeloJogador(a, p, Items.LANTERN, new BlockPos(4, 0, 0), Direction.UP);
		BlockPos aboboraVelha = porPeloJogador(a, p, Items.JACK_O_LANTERN, new BlockPos(0, 0, 4), Direction.UP);
		BlockPos lanternaNova = porPeloJogador(a, p, Items.LANTERN, new BlockPos(4, 0, 8), Direction.UP);
		BlockPos aboboraNova = porPeloJogador(a, p, Items.JACK_O_LANTERN, new BlockPos(8, 0, 4), Direction.UP);
		p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_PICKAXE));
		p.gameMode.destroyBlock(lanternaNova);
		p.gameMode.destroyBlock(aboboraNova);
		a.assertTrue(itens(level, lanternaNova, Items.LANTERN) == 1 && itens(level, lanternaNova, Items.IRON_NUGGET) == 0
				&& itens(level, lanternaNova, Items.STICK) == 0, "a lanterna arrancada nos 3 s não voltou inteira: " + itens(level, lanternaNova,
						Items.LANTERN) + " lanterna(s), " + itens(level, lanternaNova, Items.IRON_NUGGET) + " pepita(s)");
		a.assertTrue(itens(level, aboboraNova, Items.JACK_O_LANTERN) == 1 && itens(level, aboboraNova, Items.STICK) == 0,
				"a abóbora acesa arrancada nos 3 s não voltou inteira: " + itens(level, aboboraNova, Items.JACK_O_LANTERN));
		// a recém-posta: arrancada no mesmo tique, volta inteira
		BlockPos nova = porPeloJogador(a, p, Items.TORCH, new BlockPos(8, 0, 8), Direction.UP);
		p.gameMode.destroyBlock(nova);
		a.assertTrue(itens(level, nova, Items.TORCH) == 1 && itens(level, nova, Items.STICK) == 0, "a arrancada nos 3 s não voltou inteira: "
				+ itens(level, nova, Items.TORCH) + " tocha(s), " + itens(level, nova, Items.STICK) + " graveto(s)");
		a.runAfterDelay(80, () -> {
			a.assertTrue(level.getBlockState(queimada).is(BlocosDasLuzes.TOCHA_QUEIMADA), "a de resto curto não apagou: " + level.getBlockState(queimada));
			p.gameMode.destroyBlock(velha);
			p.gameMode.destroyBlock(queimada);
			p.gameMode.destroyBlock(doSetBlock);
			p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_PICKAXE));
			p.gameMode.destroyBlock(lanternaVelha);
			p.gameMode.destroyBlock(aboboraVelha);
		});
		a.runAfterDelay(90, () -> {
			a.assertTrue(itens(level, velha, Items.STICK) == 1 && itens(level, velha, Items.TORCH) == 0, "a acesa arrancada depois dos 3 s: "
					+ itens(level, velha, Items.TORCH) + " tocha(s), " + itens(level, velha, Items.STICK) + " graveto(s)");
			a.assertTrue(itens(level, queimada, Items.STICK) == 1, "a queimada não deu o graveto: " + itens(level, queimada, Items.STICK));
			a.assertTrue(itens(level, doSetBlock, Items.TORCH) == 1, "a tocha sem relógio não voltou inteira: " + itens(level, doSetBlock, Items.TORCH));
			a.assertTrue(itens(level, lanternaVelha, Items.IRON_NUGGET) == 8 && itens(level, lanternaVelha, Items.STICK) == 1
					&& itens(level, lanternaVelha, Items.LANTERN) == 0, "a lanterna arrancada depois dos 3 s: " + itens(level, lanternaVelha,
							Items.IRON_NUGGET) + " pepita(s), " + itens(level, lanternaVelha, Items.STICK) + " graveto(s), " + itens(level, lanternaVelha,
									Items.LANTERN) + " lanterna(s)");
			a.assertTrue(itens(level, aboboraVelha, Items.CARVED_PUMPKIN) == 1 && itens(level, aboboraVelha, Items.STICK) == 1
					&& itens(level, aboboraVelha, Items.JACK_O_LANTERN) == 0, "a abóbora acesa arrancada depois dos 3 s: " + itens(level, aboboraVelha,
							Items.CARVED_PUMPKIN) + " entalhada(s), " + itens(level, aboboraVelha, Items.STICK) + " graveto(s)");
			for (BlockPos q : List.of(velha, queimada, doSetBlock, nova, lanternaVelha, aboboraVelha, lanternaNova, aboboraNova)) {
				limparItens(level, q);
			}
		});
		// o relógio da arrancada sai no pulso seguinte (o tique dos 120 cai no lugar sem a luz), não ao quebrar: o AFTER da Fabric dispara
		// antes do loot
		a.runAfterDelay(130, () -> {
			a.assertTrue(LuzesQueApagam.relogio(level, velha) == null, "o relógio ficou depois do pulso no lugar sem a luz");
			a.assertTrue(LuzesQueApagam.relogio(level, nova) == null, "o relógio da arrancada nos 3 s ficou");
			GameTestsV0.remover(a, p);
			a.succeed();
		});
	}

	// ---------------------------------------------------------------- a do setBlock

	/** A tocha posta por {@code setBlock} (a dos GameTests de hoje, a de antes desta versão) não ganha relógio e fica acesa. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "j4_setblock", timeoutTicks = 300)
	public void aTochaDoSetBlockNaoGanhaRelogio(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		tempoLimpo(level);
		chao(a);
		BlockPos t = a.absolutePos(new BlockPos(4, 1, 4));
		level.setBlockAndUpdate(t, Blocks.TORCH.defaultBlockState());
		a.assertTrue(LuzesQueApagam.relogio(level, t) == null, "a tocha do setBlock ganhou relógio");
		a.runAfterDelay(200, () -> {
			a.assertTrue(level.getBlockState(t).is(Blocks.TORCH), "a tocha do setBlock mudou: " + level.getBlockState(t));
			a.assertTrue(LuzesQueApagam.relogio(level, t) == null, "a tocha do setBlock ganhou relógio depois");
			a.succeed();
		});
	}

	// ---------------------------------------------------------------- o pilar

	/**
	 * O pilar de terra posta (4 de altura) com a tocha de parede posta pelo jogador no lado do topo: roída a base (o gancho do mesmo caminho do
	 * {@code RoerOAbrigo}), a coluna desce e a tocha desce na mesma face, com o RELÓGIO junto (o resto de antes) e o pulso no lugar novo: o
	 * resto curto a apaga lá embaixo.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "j4_pilar", timeoutTicks = 300)
	public void oPilarLevaORelogio(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		tempoLimpo(level);
		chao(a);
		for (int y = 1; y <= 4; y++) {
			BlockPos q = a.absolutePos(new BlockPos(4, y, 4));
			level.setBlockAndUpdate(q, Blocks.DIRT.defaultBlockState());
			MarcaDoPosto.marcar(level, q, Blocks.DIRT);
		}
		ServerPlayer p = jogadorQuePoe(a);
		BlockPos antes = porPeloJogador(a, p, Items.TORCH, new BlockPos(4, 4, 4), Direction.EAST);
		a.assertTrue(level.getBlockState(antes).is(Blocks.WALL_TORCH), "a tocha de parede não foi posta: " + level.getBlockState(antes));
		LuzesQueApagam.definirResto(level, antes, 2000);
		a.assertTrue(TesteDasLuzes.afundar(level, a.absolutePos(new BlockPos(4, 1, 4))), "a coluna não desceu");
		BlockPos depois = antes.below();
		BlockState s = level.getBlockState(depois);
		a.assertTrue(s.is(Blocks.WALL_TORCH) && s.getValue(WallTorchBlock.FACING) == Direction.EAST, "a tocha não desceu com a coluna: " + s);
		a.assertTrue(level.getBlockState(antes).isAir(), "sobrou luz no lugar de antes: " + level.getBlockState(antes));
		RelogiosDoChunk.Relogio r = LuzesQueApagam.relogio(level, depois);
		a.assertTrue(r != null && r.resto() == 2000, "o relógio não desceu com a tocha: " + (r == null ? "nenhum" : r.resto()));
		a.assertTrue(LuzesQueApagam.relogio(level, antes) == null, "o relógio ficou no lugar de antes");
		LuzesQueApagam.definirResto(level, depois, 30);
		a.succeedWhen(() -> {
			a.assertTrue(level.getBlockState(depois).is(BlocosDasLuzes.TOCHA_QUEIMADA_PAREDE), "a tocha que desceu não apagou no lugar novo (o pulso não "
					+ "foi agendado lá): " + level.getBlockState(depois));
			tirar(a, p);
		});
	}

	// ---------------------------------------------------------------- a lanterna e a abóbora

	/**
	 * A lanterna (no chão e pendurada) e a abóbora acesa postas pelo jogador ganham o relógio de 10 a 15 min; com o resto curto, a lanterna
	 * vira a LANTERNA APAGADA (pendurada continua pendurada) e a abóbora volta a ser a abóbora entalhada, com a mesma face.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "j4_lanterna", timeoutTicks = 400)
	public void aLanternaEAAboboraQueimamNoTempoDelas(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		tempoLimpo(level);
		chao(a);
		a.setBlock(new BlockPos(6, 4, 6), Blocks.STONE.defaultBlockState());
		ServerPlayer p = jogadorQuePoe(a);
		BlockPos noChao = porPeloJogador(a, p, Items.LANTERN, new BlockPos(2, 0, 6), Direction.UP);
		BlockPos pendurada = porPeloJogador(a, p, Items.LANTERN, new BlockPos(6, 4, 6), Direction.DOWN);
		BlockPos abobora = porPeloJogador(a, p, Items.JACK_O_LANTERN, new BlockPos(6, 0, 2), Direction.UP);
		a.assertTrue(level.getBlockState(pendurada).is(Blocks.LANTERN) && level.getBlockState(pendurada).getValue(LanternBlock.HANGING),
				"a lanterna não ficou pendurada: " + level.getBlockState(pendurada));
		Direction face = level.getBlockState(abobora).getValue(CarvedPumpkinBlock.FACING);
		for (BlockPos t : List.of(noChao, pendurada, abobora)) {
			RelogiosDoChunk.Relogio r = LuzesQueApagam.relogio(level, t);
			a.assertTrue(r != null && r.resto() >= LuzesQueApagam.LANTERNA_MIN && r.resto() <= LuzesQueApagam.LANTERNA_MAX,
					"o relógio da " + level.getBlockState(t).getBlock() + ": " + (r == null ? "nenhum" : r.resto()));
			LuzesQueApagam.definirResto(level, t, 60);
		}
		a.succeedWhen(() -> {
			BlockState l = level.getBlockState(noChao);
			BlockState lp = level.getBlockState(pendurada);
			BlockState ab = level.getBlockState(abobora);
			a.assertTrue(l.is(BlocosDasLuzes.LANTERNA_APAGADA) && !l.getValue(LanternBlock.HANGING), "a lanterna do chão: " + l);
			a.assertTrue(lp.is(BlocosDasLuzes.LANTERNA_APAGADA) && lp.getValue(LanternBlock.HANGING), "a lanterna pendurada: " + lp);
			a.assertTrue(ab.is(Blocks.CARVED_PUMPKIN) && ab.getValue(CarvedPumpkinBlock.FACING) == face, "a abóbora: " + ab + " (a face era " + face + ")");
			a.assertTrue(l.getLightEmission() == 0 && lp.getLightEmission() == 0, "a lanterna apagada ainda dá luz");
			tirar(a, p);
		});
	}

	// ---------------------------------------------------------------- a cena no fogo

	/**
	 * A arena da encenação (o molde do {@code GameTestsV5.aEncenacaoNaLuzEPertoDoFogoServe}): o corredor de pedra de 34 blocos, o jogador em
	 * sobrevivência olhando para o lugar a 30 blocos (para longe do ponto de nascer do mundo), os chunks forçados. Devolve {o jogador, o
	 * lugar}; o {@code soltar} desforça os chunks.
	 */
	record Arena(ServerPlayer jogador, BlockPos pes, Runnable soltar) {
	}

	static Arena arena(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		BlockPos base = a.absolutePos(new BlockPos(1, 1, 1));
		Vec3 fora = Vec3.atCenterOf(base).subtract(Vec3.atCenterOf(level.getSharedSpawnPos())).multiply(1.0, 0.0, 1.0);
		Vec3 dir = fora.lengthSqr() < 1.0 ? new Vec3(1.0, 0.0, 0.0) : fora.normalize();
		BlockPos pes = BlockPos.containing(base.getX() + 0.5 + dir.x * 30.0, base.getY(), base.getZ() + 0.5 + dir.z * 30.0);
		int cx0 = Math.min(base.getX(), pes.getX()) - 8 >> 4;
		int cx1 = Math.max(base.getX(), pes.getX()) + 8 >> 4;
		int cz0 = Math.min(base.getZ(), pes.getZ()) - 8 >> 4;
		int cz1 = Math.max(base.getZ(), pes.getZ()) + 8 >> 4;
		for (int cx = cx0; cx <= cx1; cx++) {
			for (int cz = cz0; cz <= cz1; cz++) {
				level.setChunkForced(cx, cz, true);
			}
		}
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
		ServerPlayer j = GameTestsV5.jogador(a, new BlockPos(1, 1, 1));
		Vec3 d = Vec3.atBottomCenterOf(pes).add(0.0, 1.0, 0.0).subtract(j.getEyePosition());
		float yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90.0F;
		float pitch = (float) -(Mth.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z)) * Mth.RAD_TO_DEG);
		j.setYRot(yaw);
		j.setYHeadRot(yaw);
		j.yHeadRotO = yaw;
		j.setXRot(pitch);
		return new Arena(j, pes, () -> {
			for (int cx = cx0; cx <= cx1; cx++) {
				for (int cz = cz0; cz <= cz1; cz++) {
					level.setChunkForced(cx, cz, false);
				}
			}
		});
	}

	/**
	 * Nunca DENTRO do fogo (a Q50 b): o lugar à vista serve no escuro; com o fogo nos pés (sobre a netherrack, que o segura), não serve; com a
	 * tocha acesa nos pés (sem colisão: a revisão da J4, 28/11/2026), também não; de novo vazio, serve.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "j4_dentro_do_fogo", timeoutTicks = 200)
	public void aEncenacaoNuncaDentroDoFogo(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		Arena ar = arena(a);
		BlockPos pes = ar.pes();
		a.runAfterDelay(10, () -> {
			a.assertTrue(TesteDoDiretor.lugarDaEncenacao(level, ar.jogador(), pes) != null, "o lugar no escuro, à vista, não serve (o controle)");
			level.setBlockAndUpdate(pes.below(), Blocks.NETHERRACK.defaultBlockState());
			level.setBlockAndUpdate(pes, Blocks.FIRE.defaultBlockState());
		});
		a.runAfterDelay(14, () -> {
			a.assertTrue(level.getBlockState(pes).is(Blocks.FIRE), "o fogo do teste não ficou: " + level.getBlockState(pes));
			a.assertTrue(TesteDoDiretor.lugarDaEncenacao(level, ar.jogador(), pes) == null, "o lugar DENTRO do fogo serviu");
			level.setBlockAndUpdate(pes, Blocks.AIR.defaultBlockState());
			level.setBlockAndUpdate(pes.below(), Blocks.STONE.defaultBlockState());
		});
		a.runAfterDelay(30, () -> {
			a.assertTrue(TesteDoDiretor.lugarDaEncenacao(level, ar.jogador(), pes) != null, "sem o fogo, o lugar não serve de novo");
			level.setBlockAndUpdate(pes, Blocks.TORCH.defaultBlockState());
		});
		a.runAfterDelay(36, () -> {
			a.assertTrue(level.getBlockState(pes).is(Blocks.TORCH), "a tocha do teste não ficou: " + level.getBlockState(pes));
			a.assertTrue(TesteDoDiretor.lugarDaEncenacao(level, ar.jogador(), pes) == null, "o lugar DENTRO da tocha acesa serviu");
			level.setBlockAndUpdate(pes, Blocks.AIR.defaultBlockState());
		});
		a.runAfterDelay(52, () -> {
			a.assertTrue(TesteDoDiretor.lugarDaEncenacao(level, ar.jogador(), pes) != null, "sem a tocha, o lugar não serve de novo");
			ar.soltar().run();
			GameTestsV5.sair(a, ar.jogador());
			a.succeed();
		});
	}

	/**
	 * A ENCENADA RECUA DO CALOR (a D8 (2)): o vulto encenado a 30 blocos, com a fogueira acesa a 2 blocos dele (dentro do raio dela, 4 a 6), de
	 * noite. Ela sai da terra, olha, RECUA (a marca RECUANDO, o evento 104) e vai embora; o {@code FugirDoCalor} não a tira no meio do olhar
	 * (nenhuma fuga), embora ela esteja no raio (o controle: o {@code calorAqui}).
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "j4_recuo", timeoutTicks = 600)
	public void aEncenadaRecuaDoCalorENaoFoge(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		long relogioAntes = level.getDayTime();
		GameTestsV5.relogio(level, GameTestsV5.diaNovo(level) + 15_000L);
		Arena ar = arena(a);
		BlockPos pes = ar.pes();
		BlockPos fogueira = pes.offset(2, 0, 0);
		level.setBlockAndUpdate(fogueira, Blocks.CAMPFIRE.defaultBlockState());
		CriaturaDoVirus[] c = new CriaturaDoVirus[1];
		boolean[] visto = new boolean[3];
		Supplier<String> passo = () -> c[0] == null ? "-" : String.valueOf(TesteDaEncenacao.passo(level, c[0]));
		a.runAfterDelay(5, () -> {
			c[0] = TesteDaEncenacao.vultoEm(level, ar.jogador(), pes);
			a.assertTrue(c[0] != null, "o vulto não foi encenado perto da fogueira (o lugar: " + TesteDoDiretor.lugarDaEncenacao(level, ar.jogador(), pes) + ")");
			GameTestsV0.soDoTeste(a, c[0]);
		});
		a.onEachTick(() -> {
			if (c[0] == null || c[0].isRemoved()) {
				return;
			}
			TesteDaEncenacao.tique(level);
			visto[0] |= Marcas.tem(c[0].marcas(), Marcas.RECUANDO);
			visto[1] |= FugirDoCalor.calorAqui(c[0]) != null;
			String s = TesteDaEncenacao.passo(level, c[0]);
			visto[2] |= "INDO".equals(s) || "ENTERRANDO".equals(s);
			a.assertTrue(MetasDoAbrigo.estado(c[0]).fugas == 0, "a encenada fugiu do calor no meio da cena (o passo " + s + ")");
		});
		a.succeedWhen(() -> {
			a.assertTrue(c[0] != null, "sem o vulto");
			a.assertTrue(visto[1], "o controle: ela nunca esteve no raio da fogueira (o passo " + passo.get() + ")");
			a.assertTrue(visto[0], "ela não recuou do calor (o passo " + passo.get() + ")");
			a.assertTrue(visto[2] || c[0].isRemoved(), "ela não foi embora depois do recuo (o passo " + passo.get() + ")");
			TesteDaEncenacao.tirar(level, c[0]);
			c[0].discard();
			level.setBlockAndUpdate(fogueira, Blocks.AIR.defaultBlockState());
			ar.soltar().run();
			GameTestsV5.sair(a, ar.jogador());
			GameTestsV5.relogio(level, relogioAntes);
		});
	}

	/**
	 * A ENCENADA RECUA NO RAIO DA FOGUEIRA FORA DA CAIXA DO +2 (a revisão da J4, 28/11/2026): a criatura com a semente que o teste escolhe,
	 * encenada nos pés dados (o {@code TesteDaEncenacao.encenarAqui}), com a fogueira acesa num lugar que a caixa do "+2 perto do fogo" (±4 na
	 * horizontal, −1 a +2 na altura) não pega, mas o raio dela pega. Ela recua (a marca RECUANDO), não foge, e vai embora.
	 */
	static void recuaNoRaio(GameTestHelper a, long semente, BlockPos fogueiraRelativaAosPes, String nome) {
		ServerLevel level = a.getLevel();
		long relogioAntes = level.getDayTime();
		GameTestsV5.relogio(level, GameTestsV5.diaNovo(level) + 15_000L);
		Arena ar = arena(a);
		BlockPos pes = ar.pes();
		BlockPos fogueira = pes.offset(fogueiraRelativaAosPes);
		BlockState antes = level.getBlockState(fogueira);
		level.setBlockAndUpdate(fogueira, Blocks.CAMPFIRE.defaultBlockState());
		CriaturaDoVirus[] c = new CriaturaDoVirus[1];
		boolean[] visto = new boolean[3];
		a.runAfterDelay(3, () -> {
			String lugar = TesteDoDiretor.lugarDaEncenacao(level, ar.jogador(), pes);
			a.assertTrue(lugar != null && !lugar.contains("perto do fogo"), nome + ": o controle (o lugar serve sem o +2 do fogo): " + lugar);
			// a criatura nasce e é encenada no MESMO tique: livre um tique que fosse, o FugirDoCalor a tiraria da fogueira antes da cena. Os pés
			// relativos pela origem, não pelo relativePos: o do 1.20.1 gira 180° com a rotação NONE, e ela nascia no espelho dos pés pela
			// origem do teste, 32 blocos atrás do jogador e a 62 da fogueira (o trem da junção 34, 28/11/2026)
			BlockPos rel = pes.subtract(a.absolutePos(BlockPos.ZERO));
			a.assertTrue(a.absolutePos(rel).equals(pes), nome + ": a montagem: o teste girado (os pés relativos não voltam aos absolutos)");
			c[0] = GameTestsV0.criatura(a, rel, semente);
			a.assertTrue(c[0].blockPosition().equals(pes), nome + ": a montagem: a criatura em " + c[0].blockPosition() + ", não nos pés " + pes);
			TesteDaEncenacao.encenarAqui(level, ar.jogador(), c[0], 20);
		});
		a.onEachTick(() -> {
			if (c[0] == null || c[0].isRemoved()) {
				return;
			}
			TesteDaEncenacao.tique(level);
			visto[0] |= Marcas.tem(c[0].marcas(), Marcas.RECUANDO);
			visto[1] |= FugirDoCalor.calorAqui(c[0]) != null;
			String s = TesteDaEncenacao.passo(level, c[0]);
			visto[2] |= "INDO".equals(s) || "ENTERRANDO".equals(s);
			a.assertTrue(MetasDoAbrigo.estado(c[0]).fugas == 0, nome + ": a encenada fugiu do calor (o passo " + s + ")");
		});
		a.succeedWhen(() -> {
			a.assertTrue(c[0] != null, nome + ": sem a criatura");
			a.assertTrue(visto[1], nome + ": o controle: ela nunca esteve no raio da fogueira (o raio " + CustosDoCaminho.raioDaFogueira(semente) + ")");
			a.assertTrue(visto[0], nome + ": ela não recuou do calor (o passo " + TesteDaEncenacao.passo(level, c[0]) + ")");
			a.assertTrue(visto[2] || c[0].isRemoved(), nome + ": ela não foi embora depois do recuo");
			TesteDaEncenacao.tirar(level, c[0]);
			c[0].discard();
			level.setBlockAndUpdate(fogueira, antes);
			ar.soltar().run();
			GameTestsV5.sair(a, ar.jogador());
			GameTestsV5.relogio(level, relogioAntes);
		});
	}

	/** A 1ª semente de {@code base} em diante com o raio da fogueira {@code raio} (o {@code CustosDoCaminho.raioDaFogueira}). */
	static long sementeComRaio(long base, int raio) {
		long s = base;
		while (CustosDoCaminho.raioDaFogueira(s) != raio) {
			s++;
		}
		return s;
	}

	/** A fogueira a 5 blocos na horizontal (fora da caixa de ±4), com a criatura de raio 6: o anel do raio. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "j4_recuo_raio6", timeoutTicks = 600)
	public void aEncenadaRecuaNoRaioDaFogueiraForaDaCaixa(GameTestHelper a) {
		recuaNoRaio(a, sementeComRaio(0xA1FA_6320L, 6), new BlockPos(5, 0, 0), "a fogueira a 5 na horizontal, o raio 6");
	}

	/** A fogueira 2 blocos abaixo dos pés (o vulto no alto de um muro de 2, a fogueira ao pé: fora da caixa, que vai de −1 a +2). */
	@GameTest(template = EMPTY_STRUCTURE, batch = "j4_recuo_abaixo", timeoutTicks = 600)
	public void aEncenadaRecuaDaFogueiraAbaixoDosPes(GameTestHelper a) {
		recuaNoRaio(a, sementeComRaio(0xA1FA_6340L, 4), new BlockPos(0, -2, 0), "a fogueira 2 abaixo dos pés");
	}

	// ---------------------------------------------------------------- a medida da fração perto do fogo

	/**
	 * A FRAÇÃO DAS ENCENAÇÕES PERTO DO FOGO (a B5 da J4; a revisão, 28/11/2026: a medida não sai nas arenas da V5-p2, onde a caçadora ocupa a
	 * vaga principal e o único fogo fica aos pés dela). O jogador em sobrevivência no meio de um anel de 12 tochas postas a 24-64 blocos (a
	 * trilha que ele deixa para trás; o dono pôs 19 na sessão de 22/11), longe do ponto de nascer do mundo, olhando para um lado sorteado a
	 * cada encenação. Cada encenação sorteia os lugares como o diretor ({@code TesteDaEncenacao.sorteio}) e escolhe pela regra dele (o melhor
	 * de 3 por tique, o "boa" 5, o preferir), com o +2, o +1 e o +0 perto do fogo nos MESMOS sorteios. Não reprova pela fração: imprime-a
	 * uma vez no {@code [medida]} (acima de ~1 em 3, o pedido manda o {@code NOTA_PERTO_DO_FOGO} virar 1) e só pede uma amostra mínima. Vale
	 * no chão plano (o mundo do trem; no cliente, a laje de grama do roteiro {@code ajuste-j4-medida}): no terreno do Devils Den, as tochas
	 * caem nos telhados, fora da caixa do +2.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "j4_medida_fogo", timeoutTicks = 2400)
	public void aFracaoDasEncenacoesPertoDoFogo(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		BlockPos base = a.absolutePos(new BlockPos(1, 1, 1));
		Vec3 fora = Vec3.atCenterOf(base).subtract(Vec3.atCenterOf(level.getSharedSpawnPos())).multiply(1.0, 0.0, 1.0);
		Vec3 dir = fora.lengthSqr() < 1.0 ? new Vec3(1.0, 0.0, 0.0) : fora.normalize();
		// longe do ponto de nascer do mundo (a encenação nunca a < 24 dele): perto dele (o servidor do trem), o meio sai 160 blocos para fora;
		// e sempre fora da caixa que o /test limpa em volta da estrutura do teste (de 3 abaixo a 20 acima: no cliente ela abriu um buraco na
		// laje, e o jogador caiu 178 blocos, longe das tochas)
		double longe = fora.length() < 120.0 ? 160.0 : 12.0;
		int cx = Mth.floor(base.getX() + dir.x * longe);
		int cz = Mth.floor(base.getZ() + dir.z * longe);
		List<long[]> forcados = new ArrayList<>();
		for (int x = (cx - 72) >> 4; x <= (cx + 72) >> 4; x++) {
			for (int z = (cz - 72) >> 4; z <= (cz + 72) >> 4; z++) {
				level.setChunkForced(x, z, true);
				forcados.add(new long[] {x, z});
			}
		}
		final int encenacoes = 120;
		final int revelacoes = 60;
		int[][] total = new int[2][3];
		int[][] fogo = new int[2][3];
		int[] sorteios = new int[2];
		int[] noFogo = new int[2];
		List<BlockPos> tochas = new ArrayList<>();
		ServerPlayer[] j = new ServerPlayer[1];
		RandomSource r = RandomSource.create(0xA1FA_6350L);
		int[] feitas = new int[2];
		long[] pronto = {-1L};
		a.onEachTick(() -> {
			if (j[0] == null) {
				// o arranjo espera os chunks do anel ticarem (no mundo Devils Den do cliente, a geração leva mais que no plano do trem)
				for (int[] q : new int[][] {{0, 0}, {66, 0}, {-66, 0}, {0, 66}, {0, -66}}) {
					if (!level.isPositionEntityTicking(new BlockPos(cx + q[0], level.getMinBuildHeight() + 1, cz + q[1]))) {
						return;
					}
				}
				int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, cx, cz);
				j[0] = GameTestsV0.jogadorEmSobrevivencia(a);
				j[0].moveTo(cx + 0.5, y, cz + 0.5, 0.0F, 0.0F);
				java.util.Random rt = new java.util.Random(0xA1FA_6351L);
				for (int i = 0; i < 12; i++) {
					double ang = rt.nextDouble() * Math.PI * 2.0;
					double d = Math.sqrt(24.0 * 24.0 + rt.nextDouble() * (64.0 * 64.0 - 24.0 * 24.0));
					int tx = Mth.floor(cx + 0.5 + Math.cos(ang) * d);
					int tz = Mth.floor(cz + 0.5 + Math.sin(ang) * d);
					BlockPos t = new BlockPos(tx, level.getHeight(Heightmap.Types.MOTION_BLOCKING, tx, tz), tz);
					level.setBlockAndUpdate(t, Blocks.TORCH.defaultBlockState());
					tochas.add(t);
				}
				pronto[0] = level.getGameTime();
				return;
			}
			// a luz das tochas se espalha nos tiques seguintes: o +2 pede a luz de bloco nos pés > 0, e o motor de luz pode estar atrasado (no
			// cliente, o fill da laje enche a fila dele); espera a luz do lado de cada tocha, até 30 s
			if (level.getGameTime() - pronto[0] < 10) {
				return;
			}
			if (feitas[0] == 0 && feitas[1] == 0 && level.getGameTime() - pronto[0] < 600) {
				for (BlockPos t : tochas) {
					if (level.getBrightness(LightLayer.BLOCK, t.east(2)) <= 0) {
						return;
					}
				}
			}
			if (feitas[0] == 0 && feitas[1] == 0) {
				int acesas = 0;
				int postas = 0;
				for (BlockPos t : tochas) {
					acesas += level.getBrightness(LightLayer.BLOCK, t.east(2)) > 0 ? 1 : 0;
					postas += level.getBlockState(t).is(Blocks.TORCH) ? 1 : 0;
				}
				GameTestsV4Abrigo.medida(String.format(Locale.ROOT, "a medida do fogo: %d de %d tochas no lugar, %d com a luz espalhada, %d tiques depois "
						+ "de postas; o jogador em (%.1f, %.1f, %.1f)", postas, tochas.size(), acesas, level.getGameTime() - pronto[0], j[0].getX(), j[0].getY(),
						j[0].getZ()));
			}
			for (int n = 0; n < 4; n++) {
				int tipo = feitas[0] < encenacoes ? 0 : feitas[1] < revelacoes ? 1 : -1;
				if (tipo < 0) {
					return;
				}
				float yaw = r.nextFloat() * 360.0F;
				j[0].setYRot(yaw);
				j[0].setYHeadRot(yaw);
				j[0].yHeadRotO = yaw;
				j[0].setXRot(0.0F);
				int preferir = tipo == 0 ? TesteDaEncenacao.PREFERIR_DO_VULTO : TesteDaEncenacao.PREFERIR_DA_REVELACAO;
				List<LugarDeNascer.Achado> lista = new ArrayList<>();
				for (int k = 0; k < 3 * (preferir + 1); k++) {
					LugarDeNascer.Achado l = TesteDaEncenacao.sorteio(level, j[0], r, tipo == 1);
					lista.add(l);
					if (l != null) {
						sorteios[tipo]++;
						if (l.fogo()) {
							noFogo[tipo]++;
						}
					}
				}
				for (int bonus = 0; bonus <= 2; bonus++) {
					TesteDaEncenacao.Escolha e = TesteDaEncenacao.escolher(lista, preferir, bonus);
					if (e.lugar() != null) {
						total[tipo][bonus]++;
						if (e.lugar().fogo()) {
							fogo[tipo][bonus]++;
						}
					}
				}
				feitas[tipo]++;
			}
		});
		boolean[] impresso = new boolean[1];
		a.succeedWhen(() -> {
			a.assertTrue(feitas[0] >= encenacoes && feitas[1] >= revelacoes, "a medida ainda corre: " + feitas[0] + " vultos, " + feitas[1]
					+ " revelações");
			if (impresso[0]) {
				a.assertTrue(total[0][2] >= 10, "o vulto achou lugar em só " + total[0][2] + " de " + encenacoes + " encenações (o chão não é plano?)");
				return;
			}
			impresso[0] = true;
			String[] nomes = {"o vulto (24 a 64 blocos, de noite)", "a revelação (32 a 48, o crepúsculo)"};
			for (int t = 0; t < 2; t++) {
				GameTestsV4Abrigo.medida(String.format(Locale.ROOT,
						"a fração perto do fogo, %s, 12 tochas em anel a 24-64 blocos, %d encenações: com o +2, %d de %d (%.0f%%); com o +1, %d de %d "
								+ "(%.0f%%); com o +0, %d de %d (%.0f%%); dos sorteios que serviram, %.1f%% perto do fogo (%d de %d); o constante hoje: +%d",
						nomes[t], t == 0 ? encenacoes : revelacoes, fogo[t][2], total[t][2], pct(fogo[t][2], total[t][2]), fogo[t][1], total[t][1],
						pct(fogo[t][1], total[t][1]), fogo[t][0], total[t][0], pct(fogo[t][0], total[t][0]), pct(noFogo[t], sorteios[t]), noFogo[t],
						sorteios[t], ParametrosDaNoite.NOTA_PERTO_DO_FOGO));
			}
			for (BlockPos t : tochas) {
				level.setBlockAndUpdate(t, Blocks.AIR.defaultBlockState());
			}
			for (long[] f : forcados) {
				level.setChunkForced((int) f[0], (int) f[1], false);
			}
			GameTestsV0.remover(a, j[0]);
			// uma amostra mínima, para a fração valer (no chão plano do trem, quase toda encenação acha lugar)
			a.assertTrue(total[0][2] >= 10, "o vulto achou lugar em só " + total[0][2] + " de " + encenacoes + " encenações (o chão não é plano?)");
		});
	}

	static double pct(int parte, int todo) {
		return todo == 0 ? 0.0 : 100.0 * parte / todo;
	}

	/**
	 * Os blocos das luzes que apagam estão no registro, não dão item (o que sobra da luz não se guarda inteiro) e soltam pela tabela de
	 * loot certa (a de parede pela do chão).
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "j4_blocos")
	public void osBlocosNovosNaoTemItem(GameTestHelper a) {
		for (Block b : BlocosDasLuzes.TODOS) {
			a.assertTrue(b.asItem() == Items.AIR, "o bloco " + b + " tem item");
		}
		a.assertTrue(BlocosDasLuzes.TOCHA_BAIXA.defaultBlockState().getLightEmission() == BlocosDasLuzes.LUZ_DA_BAIXA, "a luz da chama baixa");
		a.assertTrue(BlocosDasLuzes.TOCHA_QUEIMADA_PAREDE.getDescriptionId().equals(BlocosDasLuzes.TOCHA_QUEIMADA.getDescriptionId()),
				"o nome da de parede");
		// a tabela de loot de cada um (a de parede usa a do chão): na 1ª versão, o dropsLike antes do registro guardava a do ar
		Block[][] pares = {{BlocosDasLuzes.TOCHA_QUEIMADA, BlocosDasLuzes.TOCHA_QUEIMADA_PAREDE}, {BlocosDasLuzes.TOCHA_BAIXA,
				BlocosDasLuzes.TOCHA_BAIXA_PAREDE}, {BlocosDasLuzes.TOCHA_BAIXA_ALMAS, BlocosDasLuzes.TOCHA_BAIXA_ALMAS_PAREDE},
				{BlocosDasLuzes.LANTERNA_APAGADA, BlocosDasLuzes.LANTERNA_APAGADA}};
		for (Block[] par : pares) {
			ResourceLocation esperada = BuiltInRegistries.BLOCK.getKey(par[0]).withPrefix("blocks/");
			for (Block b : par) {
				a.assertTrue(b.getLootTable().equals(esperada), "a tabela de loot de " + BuiltInRegistries.BLOCK.getKey(b) + ": " + b.getLootTable()
						+ " (esperada " + esperada + ")");
			}
		}
		a.succeed();
	}
}
