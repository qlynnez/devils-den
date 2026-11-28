package com.devilsden.dev.gametest;

import java.util.ArrayList;
import java.util.List;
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
import net.minecraft.world.level.block.state.BlockState;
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
		});
		a.runAfterDelay(90, () -> {
			a.assertTrue(itens(level, velha, Items.STICK) == 1 && itens(level, velha, Items.TORCH) == 0, "a acesa arrancada depois dos 3 s: "
					+ itens(level, velha, Items.TORCH) + " tocha(s), " + itens(level, velha, Items.STICK) + " graveto(s)");
			a.assertTrue(itens(level, queimada, Items.STICK) == 1, "a queimada não deu o graveto: " + itens(level, queimada, Items.STICK));
			a.assertTrue(itens(level, doSetBlock, Items.TORCH) == 1, "a tocha sem relógio não voltou inteira: " + itens(level, doSetBlock, Items.TORCH));
			for (BlockPos q : List.of(velha, queimada, doSetBlock, nova)) {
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

	/** Nunca DENTRO do fogo (a Q50 b): o lugar à vista serve no escuro; com o fogo nos pés (sobre a netherrack, que o segura), não serve. */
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
	 * Os blocos das luzes que apagam estão no registro, não dão item (o que sobra da luz não se guarda inteiro) e soltam pela tabela de
	 * loot certa (a de parede pela do chão).
	 */
	@GameTest(template = EMPTY_STRUCTURE)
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
