package com.devilsden.dev.gametest;

import java.util.Optional;

import com.devilsden.decoracao.BlocosDaDecoracao;
import com.devilsden.decoracao.GuardaDaMobilia;
import com.devilsden.decoracao.Mobilia;
import com.devilsden.decoracao.Mobiliar;
import com.devilsden.decoracao.bloco.BlocoGuardadoDuplo;
import com.devilsden.decoracao.bloco.BlocoMovel;
import com.devilsden.decoracao.bloco.BlocoMovelDuplo;
import com.devilsden.decoracao.bloco.GuardadoBlockEntity;
import com.devilsden.decoracao.bloco.UsoDaMobilia;
import com.devilsden.ruinas.loot.Vasculhar;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.DispenserMenu;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Os GameTests da L1, o pacote 2 (os móveis que guardam, 20/11/2026; a lista em docs/design/estudos/alpha-jogavel/lista-l1p2.md): a TELA de
 * cada tamanho (o funil, o ejetor, o baú de 2 e de 3 fileiras) e os SONS de abrir e de fechar contados (nenhum som de fechar com a tela
 * aberta, depois do tique que reconfere quem está com o móvel aberto); o VASCULHAR (a forma aberta, a marca no anexo, o de dois blocos na
 * cabeceira, o vazio pelo desenho); a CAMA que marca o renascer forçado no bloco livre ao lado, e o renascer ali. E, a pedido do integrador
 * (20/11/2026), a REDE DE SEGURANÇA do pacote 1 (o Mobiliar.redeDeSeguranca), num lote próprio: ela troca todo baú e barril do chunk.
 * <p>
 * A classe nasceu vazia na R-A1 (a Alpha jogável, 19/11/2026), já no ponto de entrada fabric-gametest do fabric.mod.json do dev: SÓ a L1
 * escreve aqui (a família dev-gt-l1). Rodam no trem, depois do build: gradlew.bat :dev:runGametest (um mundo plano novo, no criativo).
 */
public class GameTestsL1 implements FabricGameTest {
	/** O móvel no chão de pedra da estrutura vazia (8 × 8 × 8): o chão em y 0, o móvel em y 1. */
	private static BlockPos por(GameTestHelper t, int x, int z, BlockState estado) {
		ServerLevel level = t.getLevel();
		BlockPos chao = t.absolutePos(new BlockPos(x, 0, z));
		level.setBlock(chao, Blocks.STONE.defaultBlockState(), Block.UPDATE_ALL);
		BlockPos pos = chao.above();
		level.setBlock(pos, estado, Block.UPDATE_ALL);
		return pos;
	}

	private static void chao(GameTestHelper t) {
		for (int x = 0; x < 8; x++) {
			for (int z = 0; z < 8; z++) {
				t.getLevel().setBlock(t.absolutePos(new BlockPos(x, 0, z)), Blocks.STONE.defaultBlockState(), Block.UPDATE_ALL);
			}
		}
	}

	/** O jogador de teste do servidor (o ServerPlayer: abre a tela, grava o renascer), de pé ao lado do lugar. */
	private static ServerPlayer jogador(GameTestHelper t, BlockPos perto) {
		ServerPlayer p = t.makeMockServerPlayerInLevel();
		p.moveTo(perto.getX() + 0.5, perto.getY(), perto.getZ() + 0.5, 0.0F, 0.0F);
		return p;
	}

	private static void tirar(GameTestHelper t, ServerPlayer p) {
		t.getLevel().getServer().getPlayerList().remove(p);
	}

	private static BlockHitResult acerto(BlockPos pos) {
		return new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
	}

	private static int itensPerto(GameTestHelper t, BlockPos pos) {
		return t.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(3)).size();
	}

	/**
	 * A TELA DE CADA TAMANHO e os SONS contados: o criado-mudo (5, o funil), o gaveteiro (9, o ejetor), o guarda-roupa (18, o baú de 2
	 * fileiras) e o guarda-volumes (27, o de 3). Aberto: um som de abrir; o tique que reconfere (o do BlocoGuardado) não fecha nada (o
	 * isOwnContainer pela vaga reconhece o funil e o ejetor); fechado: um som de fechar.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void aTelaDeCadaTamanhoEOsSons(GameTestHelper t) {
		chao(t);
		Mobilia[] moveis = {Mobilia.CRIADO_MUDO, Mobilia.GAVETEIRO, Mobilia.GUARDA_ROUPA, Mobilia.GUARDA_VOLUMES};
		int[] lugares = {5, 9, 18, 27};
		for (int i = 0; i < moveis.length; i++) {
			Mobilia m = moveis[i];
			t.assertTrue(GuardaDaMobilia.lugares(m) == lugares[i], m + ": os lugares da lista mudaram (" + GuardaDaMobilia.lugares(m) + ")");
			BlockState estado = BlocosDaDecoracao.bloco(m).estado(0, Mobilia.Estado.INTEIRO);
			BlockPos pos = por(t, 1 + i * 2 % 6, 1 + i / 3 * 4, estado);
			t.assertTrue(t.getLevel().getBlockEntity(pos) instanceof GuardadoBlockEntity, m + ": sem a ficha");
			GuardadoBlockEntity ficha = (GuardadoBlockEntity) t.getLevel().getBlockEntity(pos);
			t.assertTrue(ficha.getContainerSize() == lugares[i], m + ": a ficha tem " + ficha.getContainerSize() + " lugares");
			ServerPlayer p = jogador(t, pos.north());
			try {
				p.openMenu(ficha);
				AbstractContainerMenu menu = p.containerMenu;
				boolean telaCerta = switch (lugares[i]) {
					case 5 -> menu instanceof HopperMenu;
					case 9 -> menu instanceof DispenserMenu;
					default -> menu instanceof ChestMenu c && c.getRowCount() * 9 == lugares[i];
				};
				t.assertTrue(telaCerta, m + ": a tela de " + lugares[i] + " é " + menu.getClass().getSimpleName());
				t.assertTrue(ficha.ehATelaDeste(menu), m + ": a tela não é a da ficha (o isOwnContainer pela vaga)");
				t.assertTrue(ficha.sonsDeAbrir() == 1 && ficha.sonsDeFechar() == 0, m + ": abrir tocou " + ficha.sonsDeAbrir() + "/" + ficha.sonsDeFechar());
				// o tique que reconfere (o BlocoGuardado.tick): com a tela aberta, nenhum som de fechar
				t.getLevel().getBlockState(pos).tick(t.getLevel(), pos, t.getLevel().random);
				t.assertTrue(ficha.sonsDeFechar() == 0, m + ": o som de fechar com a tela aberta, no tique que reconfere");
				p.closeContainer();
				t.assertTrue(ficha.sonsDeAbrir() == 1 && ficha.sonsDeFechar() == 1, m + ": fechar tocou " + ficha.sonsDeAbrir() + "/" + ficha.sonsDeFechar());
			} finally {
				tirar(t, p);
			}
		}
		t.succeed();
	}

	/**
	 * O VASCULHAR: a mochila preta (a variante 0) vira a aberta (a 6) e o 2º clique não solta nada; a gôndola marca no anexo; a gôndola
	 * tombada é o vazio (marca sem soltar); a esteira de raio-x (dois blocos) marca na cabeceira pelo clique nos pés.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void oVasculharMarcaUmaVez(GameTestHelper t) {
		chao(t);
		ServerLevel level = t.getLevel();
		Player p = t.makeMockPlayer();
		// a mochila: a forma aberta
		BlocoMovel mochila = BlocosDaDecoracao.bloco(Mobilia.MOCHILA);
		BlockPos m = por(t, 1, 1, mochila.estado(0, Mobilia.Estado.INTEIRO, 0));
		level.getBlockState(m).use(level, p, InteractionHand.MAIN_HAND, acerto(m));
		t.assertTrue(BlocoMovel.variante(level.getBlockState(m)) == 6, "a mochila preta não virou a aberta: " + level.getBlockState(m));
		int antes = itensPerto(t, m);
		level.getBlockState(m).use(level, p, InteractionHand.MAIN_HAND, acerto(m));
		t.assertTrue(itensPerto(t, m) == antes, "a mochila aberta soltou de novo");
		t.assertTrue(Vasculhar.jaVasculhado(level, m), "a mochila aberta não ficou marcada");
		// a gôndola: a marca no anexo
		BlockPos g = por(t, 4, 1, BlocosDaDecoracao.bloco(Mobilia.GONDOLA).estado(0, Mobilia.Estado.INTEIRO, 0));
		level.getBlockState(g).use(level, p, InteractionHand.MAIN_HAND, acerto(g));
		t.assertTrue(Vasculhar.jaVasculhado(level, g), "a gôndola não ficou marcada");
		antes = itensPerto(t, g);
		level.getBlockState(g).use(level, p, InteractionHand.MAIN_HAND, acerto(g));
		t.assertTrue(itensPerto(t, g) == antes, "a gôndola soltou de novo");
		// a gôndola tombada: o vazio pelo desenho (marca sem sortear)
		BlockPos tombada = por(t, 1, 4, BlocosDaDecoracao.bloco(Mobilia.GONDOLA).estado(0, Mobilia.Estado.TOMBADO, 0));
		antes = itensPerto(t, tombada);
		level.getBlockState(tombada).use(level, p, InteractionHand.MAIN_HAND, acerto(tombada));
		t.assertTrue(Vasculhar.jaVasculhado(level, tombada) && itensPerto(t, tombada) == antes, "a gôndola tombada soltou ou não marcou");
		// a esteira de raio-x, de dois blocos: a cabeceira em (5, 1, 4) e os pés ao sul (a FACING); o clique nos pés marca a cabeceira
		BlockState cab = BlocosDaDecoracao.bloco(Mobilia.ESTEIRA_DE_RAIO_X).estado(2, Mobilia.Estado.INTEIRO, 3)
				.setValue(BlocoMovelDuplo.PARTE, BlocoMovelDuplo.Parte.CABECEIRA);
		BlockPos c = por(t, 5, 4, cab);
		BlockPos pes = por(t, 5, 5, cab.setValue(BlocoMovelDuplo.PARTE, BlocoMovelDuplo.Parte.PES));
		level.getBlockState(pes).use(level, p, InteractionHand.MAIN_HAND, acerto(pes));
		t.assertTrue(Vasculhar.jaVasculhado(level, c) && !Vasculhar.jaVasculhado(level, pes), "o de dois blocos não marcou na cabeceira");
		t.succeed();
	}

	/**
	 * A CAMA: o clique na cama de solteiro grava o renascer FORÇADO no bloco livre ao lado mais perto do jogador (nunca dorme); o renascer do
	 * jogo (o Player.findRespawnPositionAndUseSpawnBlock, o caminho do /spawnpoint) acha o lugar; e o jogador renasce ali (o PlayerList.respawn).
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void aCamaMarcaORenascer(GameTestHelper t) {
		chao(t);
		ServerLevel level = t.getLevel();
		// a cabeceira em (3, 1, 3) olhando para o sul (o rumo 2): os pés em (3, 1, 4)
		BlockState cab = BlocosDaDecoracao.bloco(Mobilia.CAMA_DE_SOLTEIRO).estado(2, Mobilia.Estado.INTEIRO)
				.setValue(BlocoMovelDuplo.PARTE, BlocoMovelDuplo.Parte.CABECEIRA);
		BlockPos c = por(t, 3, 3, cab);
		por(t, 3, 4, cab.setValue(BlocoMovelDuplo.PARTE, BlocoMovelDuplo.Parte.PES));
		// o jogador a leste da cabeceira: o lugar livre mais perto é o (4, 1, 3)
		BlockPos esperado = c.east();
		ServerPlayer p = jogador(t, c.east(2));
		try {
			level.getBlockState(c).use(level, p, InteractionHand.MAIN_HAND, acerto(c));
			t.assertTrue(esperado.equals(p.getRespawnPosition()), "o renascer: " + p.getRespawnPosition() + ", o esperado " + esperado);
			t.assertTrue(p.isRespawnForced() && level.dimension().equals(p.getRespawnDimension()), "o renascer não é o forçado deste mundo");
			t.assertFalse(p.isSleeping(), "a cama fez dormir");
			t.assertTrue(UsoDaMobilia.daParaAcordar(level, esperado), "o lugar marcado não dá para acordar");
			Optional<Vec3> onde = Player.findRespawnPositionAndUseSpawnBlock(level, esperado, p.getRespawnAngle(), true, false);
			t.assertTrue(onde.isPresent() && onde.get().distanceTo(Vec3.atBottomCenterOf(esperado)) < 0.2, "o jogo não renasce ali: " + onde);
			// o renascer de verdade (o jogador novo do PlayerList, no lugar marcado)
			ServerPlayer novo = level.getServer().getPlayerList().respawn(p, false);
			p = novo;
			t.assertTrue(novo.blockPosition().equals(esperado), "o jogador renasceu em " + novo.blockPosition() + ", não em " + esperado);
		} finally {
			tirar(t, p);
		}
		t.succeed();
	}

	/**
	 * O VASCULHÁVEL DE DOIS BLOCOS POSTO À MÃO nasce "já revirado" NA CABECEIRA (o conserto da revisão independente da Alpha, 21/11/2026: o
	 * gancho da L0 marca o lugar clicado, que no BlocoMovelDuplo é o dos PÉS, e o UsoDaMobilia sorteia e marca na cabeceira). O caminho do jogo:
	 * o UseBlockCallback (o gancho do Vasculhar.registrar) e o BlockItem.place (o setPlacedBy põe a cabeceira um bloco adiante). Confere a
	 * marca, não o loot: o item põe a variante 0 da esteira, que já é vazia pelo desenho.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void aEsteiraPostaAMaoNasceReviradaNaCabeceira(GameTestHelper t) {
		chao(t);
		ServerLevel level = t.getLevel();
		BlockPos chao = t.absolutePos(new BlockPos(3, 0, 3));
		BlockHitResult acerto = new BlockHitResult(Vec3.atCenterOf(chao).add(0, 0.5, 0), Direction.UP, chao, false);
		// o jogador a 2 blocos, olhando para o sul (o yRot 0): os pés no bloco clicado, a cabeceira um bloco ao sul
		ServerPlayer p = jogador(t, chao.above().north(2));
		try {
			ItemStack item = new ItemStack(BlocosDaDecoracao.bloco(Mobilia.ESTEIRA_DE_RAIO_X).asItem());
			p.setItemInHand(InteractionHand.MAIN_HAND, item);
			UseBlockCallback.EVENT.invoker().interact(p, level, InteractionHand.MAIN_HAND, acerto);
			item.useOn(new UseOnContext(p, InteractionHand.MAIN_HAND, acerto));
			BlockPos pes = chao.above();
			BlockState e = level.getBlockState(pes);
			t.assertTrue(e.getBlock() == BlocosDaDecoracao.bloco(Mobilia.ESTEIRA_DE_RAIO_X) && e.getValue(BlocoMovelDuplo.PARTE) == BlocoMovelDuplo.Parte.PES,
					"a esteira não foi posta (os pés no lugar clicado): " + e);
			BlockPos cabeceira = BlocoGuardadoDuplo.cabeceira(e, pes);
			BlockState c = level.getBlockState(cabeceira);
			t.assertTrue(c.getBlock() == e.getBlock() && c.getValue(BlocoMovelDuplo.PARTE) == BlocoMovelDuplo.Parte.CABECEIRA,
					"a cabeceira não foi posta: " + c + " em " + cabeceira.toShortString());
			t.assertTrue(Vasculhar.jaVasculhado(level, cabeceira),
					"a cabeceira da esteira posta à mão nasceu sem a marca (o gancho marcou os pés: " + Vasculhar.jaVasculhado(level, pes) + ")");
		} finally {
			tirar(t, p);
		}
		t.succeed();
	}

	/**
	 * A REDE DE SEGURANÇA (a L1, o pacote 1, 20/11/2026; o método do pacote 1, posto aqui a pedido do integrador): o baú do jogo com a tabela
	 * de um dos 14 e o barril que sobraram no chunk viram o gaveteiro e o tambor, virados como eles, com a gravação inteira e a tabela trocada
	 * (o papel do móvel no mesmo nível, a mesma semente). Num lote próprio: a rede troca todo baú e barril do chunk inteiro, e nenhum outro
	 * teste pode estar nele ao mesmo tempo.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "l1_rede")
	public void aRedeTrocaOBauQueSobrou(GameTestHelper t) {
		ServerLevel level = t.getLevel();
		BlockPos bau = t.absolutePos(new BlockPos(1, 1, 1));
		BlockPos barril = bau.relative((bau.getX() & 15) < 15 ? Direction.EAST : Direction.WEST);
		level.setBlock(bau, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.EAST), Block.UPDATE_ALL);
		((RandomizableContainerBlockEntity) level.getBlockEntity(bau)).setLootTable(new ResourceLocation("devilsden_ruinas", "chests/casa"), 42L);
		level.setBlock(barril, Blocks.BARREL.defaultBlockState(), Block.UPDATE_ALL);
		t.assertTrue(Mobiliar.redeDeSeguranca(level, bau.getX() & ~15, bau.getZ() & ~15), "a rede não trocou nada");
		t.assertTrue(level.getBlockState(bau).is(BlocosDaDecoracao.bloco(Mobilia.GAVETEIRO)), "o baú não virou o gaveteiro");
		t.assertTrue(level.getBlockState(barril).is(BlocosDaDecoracao.bloco(Mobilia.TAMBOR)), "o barril não virou o tambor");
		CompoundTag tag = level.getBlockEntity(bau).saveWithoutMetadata();
		t.assertTrue(tag.getString("LootTable").endsWith("_t0") && tag.getLong("LootTableSeed") == 42L, "a gravação: " + tag);
		t.succeed();
	}
}
