package com.devilsden.dev.gametest;

import java.util.List;

import com.devilsden.ruinas.DevilsDenRuinas;
import com.devilsden.ruinas.bloco.PecaDaRua3;
import com.devilsden.ruinas.guardam.CandidatosDasRuinas;
import com.devilsden.ruinas.guardam.CandidatosDasRuinas.Candidato;
import com.devilsden.ruinas.guardam.CandidatosDasRuinas.Forma;
import com.devilsden.ruinas.guardam.RuinasQueGuardam;
import com.devilsden.ruinas.loot.Vasculhar;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/**
 * Os GameTests da L3 (as Ruínas guardam, 20/11/2026; a lista em docs/design/estudos/alpha-jogavel/lista-l3.md): os candidatos existem no jogo
 * com as propriedades e os valores da lista; o clique solta uma vez e passa à forma aberta (a caixa militar) ou marca o lugar no anexo do
 * chunk (as gavetas: o 2º clique "já foi revirado", o chunk marcado para salvar); a porta do contêiner abre os 4 com um sorteio só e a
 * banca de jornal, as 12; o bloco posto pelo jogador nasce marcado. O sair e voltar ao chunk é a rodada alpha-l3 (o anexo grava com o chunk:
 * o VasculharTest da L0).
 * <p>
 * A classe nasceu vazia na R-A1 (a Alpha jogável, 19/11/2026), já no ponto de entrada fabric-gametest do fabric.mod.json do dev: SÓ a L3
 * escreve aqui. Rodam no trem, depois do build: gradlew.bat :dev:runGametest (um mundo plano novo, no criativo).
 */
public class GameTestsL3 implements FabricGameTest {
	private static Block bloco(String id) {
		return BuiltInRegistries.BLOCK.get(new ResourceLocation(DevilsDenRuinas.MOD_ID, id));
	}

	/** O chão de pedra em y = 0 no teste inteiro (0..7, 0, 0..7): o contêiner de 6, de z = 1 a z = 6, fica todo em cima dele. */
	private static void chao(GameTestHelper t) {
		for (int x = 0; x < 8; x++) {
			for (int z = 0; z < 8; z++) {
				t.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
			}
		}
	}

	private static int itensPerto(GameTestHelper t, BlockPos abs) {
		return t.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(abs).inflate(3.0)).size();
	}

	@SuppressWarnings({"rawtypes", "unchecked"})
	private static BlockState com(BlockState s, String nome, String valor) {
		Property p = s.getBlock().getStateDefinition().getProperty(nome);
		return s.setValue(p, (Comparable) p.getValue(valor).orElseThrow());
	}

	/** Os 23 existem no jogo; os 13 que guardam estão no índice, com as propriedades e os valores de verdade; os 10 que não, fora dele. */
	@GameTest(template = EMPTY_STRUCTURE)
	public void osCandidatosExistemNoJogo(GameTestHelper t) {
		for (Candidato c : CandidatosDasRuinas.TODOS) {
			Block b = bloco(c.id());
			t.assertTrue(b != Blocks.AIR, "devilsden_ruinas:" + c.id() + " não está no registro");
			t.assertTrue(c.guarda() == RuinasQueGuardam.blocos().containsKey(b), c.id() + ": a decisão e o índice do clique");
			for (Forma f : c.formas()) {
				if (f.propriedade() == null) {
					continue;
				}
				Property<?> p = b.getStateDefinition().getProperty(f.propriedade());
				t.assertTrue(p != null, c.id() + " sem a propriedade " + f.propriedade());
				for (String v : f.valores()) {
					t.assertTrue(p.getValue(v).isPresent(), c.id() + ": " + f.propriedade() + "=" + v + " não existe");
				}
				t.assertTrue(f.aberta() == null || p.getValue(f.aberta()).isPresent(), c.id() + ": a aberta " + f.aberta() + " não existe");
			}
		}
		t.succeed();
	}

	/** A caixa militar fechada: o clique vasculha uma vez e passa à aberta com a palha (a forma 1); a aberta não guarda mais. */
	@GameTest(template = EMPTY_STRUCTURE)
	public void aCaixaMilitarVasculhaUmaVezEAbre(GameTestHelper t) {
		chao(t);
		BlockPos rel = new BlockPos(2, 1, 2);
		t.setBlock(rel, com(bloco("caixa_militar").defaultBlockState(), "forma", "0"));
		ServerLevel level = t.getLevel();
		BlockPos abs = t.absolutePos(rel);
		RuinasQueGuardam.Alvo alvo = RuinasQueGuardam.alvo(level, abs, Direction.UP);
		t.assertTrue(alvo != null, "a caixa fechada não guarda");
		int antes = itensPerto(t, abs);
		RuinasQueGuardam.Resultado r = RuinasQueGuardam.revirar(level, alvo, null, 1.0);
		t.assertTrue(r == RuinasQueGuardam.Resultado.ACHOU || r == RuinasQueGuardam.Resultado.NADA, "o 1º clique deu " + r);
		int soltou = itensPerto(t, abs) - antes;
		t.assertTrue(r == RuinasQueGuardam.Resultado.ACHOU ? soltou >= 1 && soltou <= Vasculhar.MAXIMO_DE_PILHAS : soltou == 0,
				"o 1º clique (" + r + ") soltou " + soltou + " pilhas");
		t.assertTrue("1".equals(RuinasQueGuardam.valor(level.getBlockState(abs), "forma")), "a caixa não passou à aberta com a palha");
		t.assertTrue(RuinasQueGuardam.alvo(level, abs, Direction.UP) == null, "a aberta ainda guarda (soltaria de novo)");
		t.succeed();
	}

	/** As gavetas do cofre (sem a forma aberta): a marca no anexo; o 2º clique é "já foi revirado"; o chunk fica para salvar. */
	@GameTest(template = EMPTY_STRUCTURE)
	public void asGavetasMarcamNoAnexo(GameTestHelper t) {
		chao(t);
		BlockPos rel = new BlockPos(2, 1, 2);
		t.setBlock(rel, bloco("gavetas_do_cofre"));
		ServerLevel level = t.getLevel();
		BlockPos abs = t.absolutePos(rel);
		RuinasQueGuardam.Alvo alvo = RuinasQueGuardam.alvo(level, abs, Direction.NORTH);
		t.assertTrue(alvo != null, "as gavetas não guardam");
		t.assertTrue(!Vasculhar.jaVasculhado(level, abs), "o lugar nasceu marcado");
		level.getChunkAt(abs).setUnsaved(false);
		RuinasQueGuardam.Resultado r = RuinasQueGuardam.revirar(level, alvo, null, 1.0);
		t.assertTrue(r == RuinasQueGuardam.Resultado.ACHOU || r == RuinasQueGuardam.Resultado.NADA, "o 1º clique deu " + r);
		t.assertTrue(Vasculhar.jaVasculhado(level, abs), "a marca não ficou no anexo");
		t.assertTrue(level.getChunkAt(abs).isUnsaved(), "o chunk não ficou marcado para salvar (a marca sumiria)");
		int antes = itensPerto(t, abs);
		RuinasQueGuardam.Resultado r2 = RuinasQueGuardam.revirar(level, RuinasQueGuardam.alvo(level, abs, Direction.NORTH), null, 1.0);
		t.assertTrue(r2 == RuinasQueGuardam.Resultado.JA_VASCULHADO, "o 2º clique deu " + r2);
		t.assertTrue(itensPerto(t, abs) == antes, "o 2º clique soltou");
		t.succeed();
	}

	/**
	 * Dois contêineres empilhados (a porta 2 × 2 de cada, virada para o norte): o clique no bloco de cima à direita do de cima abre as 4 da
	 * porta dele, com um sorteio só (a carga, que não tem vazio por dentro: sempre solta), e a porta do de baixo continua fechada.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void aPortaDoConteinerAbreAs4(GameTestHelper t) {
		chao(t);
		Block conteiner = bloco("conteiner");
		BlockState porta = com(com(conteiner.defaultBlockState(), "parte", "porta"), "facing", "north");
		BlockState lado = com(porta, "parte", "lado");
		for (int y = 1; y <= 4; y++) {
			for (int x = 1; x <= 2; x++) {
				t.setBlock(new BlockPos(x, y, 1), porta);
				t.setBlock(new BlockPos(x, y, 2), lado);
			}
		}
		ServerLevel level = t.getLevel();
		BlockPos clicado = t.absolutePos(new BlockPos(2, 4, 1));
		t.assertTrue(RuinasQueGuardam.alvo(level, clicado, Direction.UP) == null, "a porta abriu pelo teto");
		RuinasQueGuardam.Alvo alvo = RuinasQueGuardam.alvo(level, clicado, Direction.NORTH);
		t.assertTrue(alvo != null, "a porta fechada não guarda");
		t.assertTrue(alvo.grupo().size() == 4, "a porta tem " + alvo.grupo().size() + " blocos");
		t.assertTrue(alvo.chave().equals(t.absolutePos(new BlockPos(1, 3, 1))), "a chave da porta de cima: " + alvo.chave());
		int antes = itensPerto(t, alvo.chave());
		RuinasQueGuardam.Resultado r = RuinasQueGuardam.revirar(level, alvo, null, 1.0);
		t.assertTrue(r == RuinasQueGuardam.Resultado.ACHOU, "a carga a 100% deu " + r);
		int soltou = itensPerto(t, alvo.chave()) - antes;
		t.assertTrue(soltou >= 1 && soltou <= Vasculhar.MAXIMO_DE_PILHAS, "a porta soltou " + soltou + " pilhas");
		for (int y = 1; y <= 4; y++) {
			for (int x = 1; x <= 2; x++) {
				String parte = RuinasQueGuardam.valor(level.getBlockState(t.absolutePos(new BlockPos(x, y, 1))), "parte");
				String esperada = y >= 3 ? "aberta" : "porta";
				t.assertTrue(esperada.equals(parte), "o bloco (" + x + ", " + y + ") da porta está " + parte + ", e não " + esperada);
			}
		}
		t.assertTrue(Vasculhar.jaVasculhado(level, alvo.chave()), "a chave da porta não ficou marcada");
		RuinasQueGuardam.Alvo debaixo = RuinasQueGuardam.alvo(level, t.absolutePos(new BlockPos(1, 2, 1)), Direction.NORTH);
		t.assertTrue(debaixo != null && debaixo.chave().equals(t.absolutePos(new BlockPos(1, 1, 1))), "a porta de baixo é outra");
		t.succeed();
	}

	/** A banca de jornal fechada (3 × 2 por 2 de alto): o clique num canto de trás, em cima, abre as 12 e marca a chave (a parte 1 de baixo). */
	@GameTest(template = EMPTY_STRUCTURE)
	public void aBancaDeJornalAbreAs12(GameTestHelper t) {
		chao(t);
		Block banca = bloco("banca_de_jornal");
		// virada para o norte: a parte 0 a oeste (o anti-horário da frente), as de trás ao sul
		for (int h = 0; h < 2; h++) {
			for (int fila = 0; fila < 2; fila++) {
				for (int col = 0; col < 3; col++) {
					BlockState s = com(com(com(com(banca.defaultBlockState(), "facing", "north"), "parte", String.valueOf(fila * 3 + col)), "cima",
							String.valueOf(h == 1)), "estado", "0");
					t.setBlock(new BlockPos(1 + col, 1 + h, 1 + fila), s);
				}
			}
		}
		ServerLevel level = t.getLevel();
		RuinasQueGuardam.Alvo alvo = RuinasQueGuardam.alvo(level, t.absolutePos(new BlockPos(3, 2, 2)), Direction.EAST);
		t.assertTrue(alvo != null, "a banca fechada não guarda");
		t.assertTrue(alvo.chave().equals(t.absolutePos(new BlockPos(2, 1, 1))), "a chave da banca: " + alvo.chave());
		t.assertTrue(alvo.grupo().size() == 12, "a banca tem " + alvo.grupo().size() + " blocos");
		RuinasQueGuardam.Resultado r = RuinasQueGuardam.revirar(level, alvo, null, 1.0);
		t.assertTrue(r == RuinasQueGuardam.Resultado.ACHOU || r == RuinasQueGuardam.Resultado.NADA, "a banca deu " + r);
		for (BlockPos p : alvo.grupo()) {
			t.assertTrue("1".equals(RuinasQueGuardam.valor(level.getBlockState(p), "estado")), "a banca não abriu em " + p);
		}
		t.assertTrue(Vasculhar.jaVasculhado(level, alvo.chave()), "a chave da banca não ficou marcada");
		t.succeed();
	}

	/**
	 * O bloco que o jogador põe nasce marcado: a caixa fechada posta à mão não solta (o abuso de quebrar a aberta e pôr de novo). A marca é a
	 * central do Vasculhar (o gancho de colocação da L0 para a tag vasculhaveis): este teste a prova nos blocos das Ruínas, pelo evento
	 * inteiro do UseBlockCallback (o gancho da L0 e o clique da L3).
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void oBlocoPostoPeloJogadorNasceMarcado(GameTestHelper t) {
		chao(t);
		ServerLevel level = t.getLevel();
		Block caixa = bloco("caixa_militar");
		Player jogador = t.makeMockPlayer();
		jogador.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(caixa.asItem()));
		BlockPos chao = t.absolutePos(new BlockPos(2, 0, 2));
		BlockHitResult acerto = new BlockHitResult(Vec3.atCenterOf(chao).add(0, 0.5, 0), Direction.UP, chao, false);
		UseBlockCallback.EVENT.invoker().interact(jogador, level, InteractionHand.MAIN_HAND, acerto);
		BlockPos onde = chao.above();
		t.assertTrue(Vasculhar.jaVasculhado(level, onde), "o lugar da colocação não ficou marcado");
		level.setBlock(onde, com(caixa.defaultBlockState(), "forma", "0").setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH), Block.UPDATE_ALL);
		RuinasQueGuardam.Alvo alvo = RuinasQueGuardam.alvo(level, onde, Direction.UP);
		t.assertTrue(alvo != null, "a caixa fechada posta não é um lugar");
		int antes = itensPerto(t, onde);
		RuinasQueGuardam.Resultado r = RuinasQueGuardam.revirar(level, alvo, jogador, 1.0);
		t.assertTrue(r == RuinasQueGuardam.Resultado.JA_VASCULHADO, "a caixa posta pelo jogador deu " + r);
		t.assertTrue(itensPerto(t, onde) == antes, "a caixa posta pelo jogador soltou");
		t.assertTrue("0".equals(RuinasQueGuardam.valor(level.getBlockState(onde), "forma")), "a caixa posta mudou de forma");
		t.succeed();
	}

	/** Os que não guardam: o clique segue para o jogo (o alvo é null em toda forma). */
	@GameTest(template = EMPTY_STRUCTURE)
	public void osQueNaoGuardamNaoVasculham(GameTestHelper t) {
		chao(t);
		ServerLevel level = t.getLevel();
		BlockPos rel = new BlockPos(2, 1, 2);
		for (Candidato c : CandidatosDasRuinas.TODOS) {
			if (c.guarda()) {
				continue;
			}
			for (BlockState s : bloco(c.id()).getStateDefinition().getPossibleStates()) {
				t.setBlock(rel, s);
				t.assertTrue(RuinasQueGuardam.alvo(level, t.absolutePos(rel), null) == null, c.id() + " vasculha em " + s);
			}
		}
		List.of("lado", "aberta").forEach(parte -> {
			t.setBlock(rel, com(bloco("conteiner").defaultBlockState(), "parte", parte));
			t.assertTrue(RuinasQueGuardam.alvo(level, t.absolutePos(rel), null) == null, "o contêiner " + parte + " vasculha");
		});
		t.succeed();
	}

	// ---------------------------------------------------------------------------------------------- a revisão independente de 21/11/2026
	// O achado 0 (confirmado pelo cético): no bloco de vários (a banca de jornal, a caçamba de entulho, o guichê, a porta do contêiner), a
	// chave do grupo cai fora do lugar que o gancho de colocação marcou; o revirar agora confere e marca o grupo inteiro. Os testes da banca,
	// da caçamba e do guichê vão pelo caminho do item: o clique com o item na mão (o UseBlockCallback inteiro: o gancho da L0 e o clique da
	// L3) e o BlockItem.place. Os da porta do contêiner (a quebrada, as pilhas, as lado a lado e a atravessada; a 3ª onda e a 4ª: a porta
	// pela votação do PortaDoConteiner) montam o contêiner pelo setBlock e clicam pelo alvo e pelo revirar, como o clique faz.

	/** Põe o bloco pelo caminho do item, contra a face 'face' do bloco em 'contraRel'; devolve o lugar posto (absoluto). */
	private static BlockPos porPelaMao(GameTestHelper t, Player jogador, Block bloco, BlockPos contraRel, Direction face) {
		ServerLevel level = t.getLevel();
		ItemStack item = new ItemStack(bloco.asItem());
		jogador.setItemInHand(InteractionHand.MAIN_HAND, item);
		// agachado, como o jogador que põe um bloco contra outro que se usa (o guichê de baixo, que guarda): o jogo não usa o bloco, põe o item
		jogador.setShiftKeyDown(true);
		BlockPos contra = t.absolutePos(contraRel);
		BlockHitResult acerto = new BlockHitResult(Vec3.atCenterOf(contra).relative(face, 0.5), face, contra, false);
		InteractionResult clique = UseBlockCallback.EVENT.invoker().interact(jogador, level, InteractionHand.MAIN_HAND, acerto);
		t.assertTrue(clique == InteractionResult.PASS, "o clique com o item não seguiu para o jogo: " + clique);
		InteractionResult posto = ((BlockItem) item.getItem()).place(new BlockPlaceContext(jogador, InteractionHand.MAIN_HAND, item, acerto));
		t.assertTrue(posto.consumesAction(), "o BlockItem não pôs " + bloco + ": " + posto);
		jogador.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
		jogador.setShiftKeyDown(false);
		BlockPos onde = contra.relative(face);
		t.assertTrue(level.getBlockState(onde).is(bloco), "o lugar posto não tem " + bloco);
		return onde;
	}

	/** O bloco posto pelo item não solta, nem muda: o clique (pelo revirar a 100%) é "já revirado". */
	private static void naoSolta(GameTestHelper t, Player jogador, BlockPos onde, Direction face, String nome) {
		ServerLevel level = t.getLevel();
		BlockState antes = level.getBlockState(onde);
		RuinasQueGuardam.Alvo alvo = RuinasQueGuardam.alvo(level, onde, face);
		t.assertTrue(alvo != null, nome + " posta à mão não é um lugar (a forma padrão do item é a que guarda)");
		t.assertTrue(!alvo.chave().equals(onde) || alvo.grupo().size() == 1, nome + ": a chave do grupo caiu no lugar posto");
		int itens = itensPerto(t, onde);
		RuinasQueGuardam.Resultado r = RuinasQueGuardam.revirar(level, alvo, jogador, 1.0);
		t.assertTrue(r == RuinasQueGuardam.Resultado.JA_VASCULHADO, nome + " posta à mão deu " + r + " (o loot sem fim)");
		t.assertTrue(itensPerto(t, onde) == itens, nome + " posta à mão soltou");
		t.assertTrue(level.getBlockState(onde) == antes, nome + " posta à mão mudou de forma");
	}

	/** A banca de jornal posta à mão (parte 0, de cima, fechada: a chave cai embaixo, ao lado) não solta. */
	@GameTest(template = EMPTY_STRUCTURE)
	public void aBancaDeJornalPostaAMaoNaoSolta(GameTestHelper t) {
		chao(t);
		Player jogador = t.makeMockPlayer();
		BlockPos onde = porPelaMao(t, jogador, bloco("banca_de_jornal"), new BlockPos(2, 0, 2), Direction.UP);
		naoSolta(t, jogador, onde, Direction.NORTH, "a banca de jornal");
		t.succeed();
	}

	/** A caçamba de entulho posta à mão (parte 0, cheia: a chave cai ao lado) não solta. */
	@GameTest(template = EMPTY_STRUCTURE)
	public void aCacambaDeEntulhoPostaAMaoNaoSolta(GameTestHelper t) {
		chao(t);
		Player jogador = t.makeMockPlayer();
		BlockPos onde = porPelaMao(t, jogador, bloco("cacamba_de_entulho"), new BlockPos(2, 0, 2), Direction.UP);
		naoSolta(t, jogador, onde, Direction.UP, "a caçamba de entulho");
		t.succeed();
	}

	/**
	 * O guichê posto à mão em cima de um guichê gerado (a chave cai na metade de cima do gerado) não solta; o gerado vasculha uma vez, e a
	 * metade de cima dele, depois, é "já revirado".
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void oGuicheSobreUmGuicheNaoSolta(GameTestHelper t) {
		chao(t);
		ServerLevel level = t.getLevel();
		Block guiche = bloco("guiche");
		BlockState baixo = com(com(com(guiche.defaultBlockState(), "facing", "north"), "cima", "false"), "estado", "0");
		t.setBlock(new BlockPos(2, 1, 2), baixo);
		t.setBlock(new BlockPos(2, 2, 2), com(baixo, "cima", "true"));
		Player jogador = t.makeMockPlayer();
		BlockPos onde = porPelaMao(t, jogador, guiche, new BlockPos(2, 2, 2), Direction.UP);
		naoSolta(t, jogador, onde, Direction.NORTH, "o guichê sobre um guichê");
		// o gerado: o clique na metade de baixo vasculha uma vez e marca as duas metades
		RuinasQueGuardam.Alvo gerado = RuinasQueGuardam.alvo(level, t.absolutePos(new BlockPos(2, 1, 2)), Direction.NORTH);
		t.assertTrue(gerado != null && gerado.chave().equals(t.absolutePos(new BlockPos(2, 1, 2))), "o guichê gerado não é um lugar");
		RuinasQueGuardam.Resultado r = RuinasQueGuardam.revirar(level, gerado, null, 1.0);
		t.assertTrue(r == RuinasQueGuardam.Resultado.ACHOU || r == RuinasQueGuardam.Resultado.NADA, "o guichê gerado deu " + r);
		t.assertTrue(Vasculhar.jaVasculhado(level, t.absolutePos(new BlockPos(2, 2, 2))), "a metade de cima do gerado não ficou marcada");
		RuinasQueGuardam.Alvo deCima = RuinasQueGuardam.alvo(level, t.absolutePos(new BlockPos(2, 2, 2)), Direction.NORTH);
		t.assertTrue(deCima != null && RuinasQueGuardam.revirar(level, deCima, null, 1.0) == RuinasQueGuardam.Resultado.JA_VASCULHADO,
				"a metade de cima do gerado soltou de novo");
		t.succeed();
	}

	/**
	 * A porta do contêiner com o bloco de baixo à esquerda quebrado: a porta só sorteia INTEIRA (as 4 posições fechadas; a decisão do
	 * integrador de 21/11/2026), então o que sobra dela não solta nada, por nenhum dos blocos, e nada muda de forma.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void aPortaComUmBlocoQuebradoNaoSolta(GameTestHelper t) {
		chao(t);
		ServerLevel level = t.getLevel();
		BlockState porta = com(com(bloco("conteiner").defaultBlockState(), "parte", "porta"), "facing", "north");
		for (int y = 1; y <= 2; y++) {
			for (int x = 1; x <= 2; x++) {
				t.setBlock(new BlockPos(x, y, 1), porta);
				t.setBlock(new BlockPos(x, y, 2), com(porta, "parte", "lado"));
			}
		}
		t.setBlock(new BlockPos(1, 1, 1), Blocks.AIR);
		BlockPos centro = t.absolutePos(new BlockPos(1, 1, 1));
		int antes = itensPerto(t, centro);
		for (BlockPos rel : List.of(new BlockPos(1, 2, 1), new BlockPos(2, 1, 1), new BlockPos(2, 2, 1))) {
			RuinasQueGuardam.Alvo alvo = RuinasQueGuardam.alvo(level, t.absolutePos(rel), Direction.NORTH);
			t.assertTrue(alvo != null, "o bloco fechado " + rel + " da porta quebrada não é um lugar");
			RuinasQueGuardam.Resultado r = RuinasQueGuardam.revirar(level, alvo, null, 1.0);
			t.assertTrue(r == RuinasQueGuardam.Resultado.JA_VASCULHADO, "o bloco " + rel + " da porta quebrada deu " + r);
			t.assertTrue("porta".equals(RuinasQueGuardam.valor(level.getBlockState(t.absolutePos(rel)), "parte")), "o bloco " + rel + " abriu");
		}
		t.assertTrue(itensPerto(t, centro) == antes, "a porta quebrada soltou");
		t.succeed();
	}

	/**
	 * A PILHA de 2 contêineres (o pátio): o de baixo com a porta ABERTA (18% por nível), o de cima FECHADA, e o bloco mais baixo da coluna
	 * da esquerda quebrado. A porta sai da votação do próprio contêiner (o PortaDoConteiner: a fatia da porta, só com as portas fechadas, e a
	 * do corpo, intacta), e o bloco quebrado não desloca nada: o 1º clique, em (1, 3), já sorteia UMA vez, com a chave (1, 3), e abre as 4;
	 * os outros 3 cliques acham a porta já aberta.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void aPilhaComOBlocoMaisBaixoQuebradoSorteiaUmaVez(GameTestHelper t) {
		chao(t);
		ServerLevel level = t.getLevel();
		BlockState porta = com(com(bloco("conteiner").defaultBlockState(), "parte", "porta"), "facing", "north");
		BlockState aberta = com(porta, "parte", "aberta");
		for (int y = 1; y <= 4; y++) {
			for (int x = 1; x <= 2; x++) {
				t.setBlock(new BlockPos(x, y, 1), y <= 2 ? aberta : porta);
				t.setBlock(new BlockPos(x, y, 2), com(porta, "parte", "lado"));
			}
		}
		t.setBlock(new BlockPos(1, 1, 1), Blocks.AIR);
		BlockPos centro = t.absolutePos(new BlockPos(1, 3, 1));
		int antes = itensPerto(t, centro);
		int sorteios = 0;
		for (BlockPos rel : List.of(new BlockPos(1, 3, 1), new BlockPos(1, 4, 1), new BlockPos(2, 3, 1), new BlockPos(2, 4, 1))) {
			RuinasQueGuardam.Alvo alvo = RuinasQueGuardam.alvo(level, t.absolutePos(rel), Direction.NORTH);
			if (alvo == null) {
				// já aberto pelo sorteio da mesma porta
				t.assertTrue("aberta".equals(RuinasQueGuardam.valor(level.getBlockState(t.absolutePos(rel)), "parte")), "o bloco " + rel
						+ " não guarda e não está aberto");
				continue;
			}
			RuinasQueGuardam.Resultado r = RuinasQueGuardam.revirar(level, alvo, null, 1.0);
			t.assertTrue(r == RuinasQueGuardam.Resultado.ACHOU || r == RuinasQueGuardam.Resultado.JA_VASCULHADO, "o bloco " + rel + " deu " + r);
			sorteios += r == RuinasQueGuardam.Resultado.ACHOU ? 1 : 0;
		}
		t.assertTrue(sorteios == 1, "a porta de cima da pilha sorteou " + sorteios + " vezes");
		int soltou = itensPerto(t, centro) - antes;
		t.assertTrue(soltou >= 1 && soltou <= Vasculhar.MAXIMO_DE_PILHAS, "a porta de cima soltou " + soltou + " pilhas");
		for (int x = 1; x <= 2; x++) {
			for (int y = 3; y <= 4; y++) {
				t.assertTrue("aberta".equals(RuinasQueGuardam.valor(level.getBlockState(t.absolutePos(new BlockPos(x, y, 1))), "parte")),
						"a porta de cima não abriu em (" + x + ", " + y + ")");
			}
		}
		t.succeed();
	}

	// ---------------------------------------------------------------------------------------------- a 3ª onda (21/11/2026): a porta pela geometria
	// O D16 e o D24: o grupo da porta saía da paridade no plano da porta, e o bloco de porta quebrado embaixo (ou ao lado) deslocava os pares:
	// a porta INTEIRA ficava sem sorteio. Desde a 4ª onda, a porta sai da votação do próprio contêiner, a fatia da porta e as do corpo (o
	// PortaDoConteiner; o PortaDoConteinerTest, sem o jogo). E a atravessada (o caso do integrador): meia porta de um contêiner e meia do
	// vizinho nunca sorteia.

	/**
	 * Um contêiner de 6 de porta ao norte, como o da geração: a porta 'parte' de x0 a x0+1 e de y0 a y0+1 em z = 1, o corpo (o lado) de
	 * z = 2 a z = 6, a cor 'cor'.
	 */
	private static void conteiner(GameTestHelper t, int x0, int y0, String parte, String cor) {
		BlockState base = com(com(com(bloco("conteiner").defaultBlockState(), "facing", "north"), "cor", cor), "parte", parte);
		for (int x = x0; x <= x0 + 1; x++) {
			for (int y = y0; y <= y0 + 1; y++) {
				t.setBlock(new BlockPos(x, y, 1), base);
				for (int z = 2; z <= 6; z++) {
					t.setBlock(new BlockPos(x, y, z), com(base, "parte", "lado"));
				}
			}
		}
	}

	/** Clica (pelo alvo e pelo revirar, a 100%) em cada bloco dado, pela face da porta; devolve quantos sorteios houve. */
	private static int sorteios(GameTestHelper t, int[][] blocos) {
		ServerLevel level = t.getLevel();
		int n = 0;
		for (int[] b : blocos) {
			BlockPos abs = t.absolutePos(new BlockPos(b[0], b[1], 1));
			RuinasQueGuardam.Alvo alvo = RuinasQueGuardam.alvo(level, abs, Direction.NORTH);
			if (alvo == null) {
				t.assertTrue(!"porta".equals(RuinasQueGuardam.valor(level.getBlockState(abs), "parte")), "o bloco fechado (" + b[0] + ", " + b[1]
						+ ") não é um lugar");
				continue;
			}
			RuinasQueGuardam.Resultado r = RuinasQueGuardam.revirar(level, alvo, null, 1.0);
			t.assertTrue(r == RuinasQueGuardam.Resultado.ACHOU || r == RuinasQueGuardam.Resultado.JA_VASCULHADO, "o bloco (" + b[0] + ", "
					+ b[1] + ") deu " + r);
			n += r == RuinasQueGuardam.Resultado.ACHOU ? 1 : 0;
		}
		return n;
	}

	private static void abertas(GameTestHelper t, int x0, int y0, boolean abertas, String caso) {
		for (int x = x0; x <= x0 + 1; x++) {
			for (int y = y0; y <= y0 + 1; y++) {
				String parte = RuinasQueGuardam.valor(t.getLevel().getBlockState(t.absolutePos(new BlockPos(x, y, 1))), "parte");
				t.assertTrue(("aberta".equals(parte)) == abertas, caso + ": o bloco (" + x + ", " + y + ") está " + parte);
			}
		}
	}

	/** O D16: a pilha de 2 fechados, a de baixo vasculhada e as DUAS colunas de baixo dela quebradas; a de cima, intacta, sorteia UMA vez. */
	@GameTest(template = EMPTY_STRUCTURE)
	public void aPilhaComAsDuasColunasDeBaixoQuebradasSorteiaUmaVez(GameTestHelper t) {
		chao(t);
		conteiner(t, 1, 1, "porta", "azul");
		conteiner(t, 1, 3, "porta", "azul");
		t.assertTrue(sorteios(t, new int[][] {{1, 1}}) == 1, "a porta de baixo não sorteou");
		t.setBlock(new BlockPos(1, 1, 1), Blocks.AIR);
		t.setBlock(new BlockPos(2, 1, 1), Blocks.AIR);
		int n = sorteios(t, new int[][] {{1, 3}, {2, 3}, {1, 4}, {2, 4}});
		t.assertTrue(n == 1, "a porta de cima, intacta, sorteou " + n + " vezes (o D16: antes 0)");
		abertas(t, 1, 3, true, "o D16");
		t.succeed();
	}

	/** O D16 de lado: A e B lado a lado, A vasculhado e a coluna da esquerda dele quebrada inteira; B, intacto, sorteia UMA vez. */
	@GameTest(template = EMPTY_STRUCTURE)
	public void asPortasLadoALadoSorteiamUmaVez(GameTestHelper t) {
		chao(t);
		conteiner(t, 1, 1, "porta", "azul");
		conteiner(t, 3, 1, "porta", "azul");
		t.assertTrue(sorteios(t, new int[][] {{1, 1}}) == 1, "a porta de A não sorteou");
		t.setBlock(new BlockPos(1, 1, 1), Blocks.AIR);
		t.setBlock(new BlockPos(1, 2, 1), Blocks.AIR);
		int n = sorteios(t, new int[][] {{3, 1}, {4, 1}, {3, 2}, {4, 2}});
		t.assertTrue(n == 1, "a porta de B, intacta, sorteou " + n + " vezes (o D16 de lado: antes 0)");
		abertas(t, 3, 1, true, "o D16 de lado");
		t.succeed();
	}

	/** O D24: a de baixo ABERTA de fábrica, a de cima fechada, os dois blocos mais baixos quebrados: a de cima sorteia UMA vez. */
	@GameTest(template = EMPTY_STRUCTURE)
	public void aPilhaComOsDoisBlocosMaisBaixosQuebradosSorteiaUmaVez(GameTestHelper t) {
		chao(t);
		conteiner(t, 1, 1, "aberta", "verde");
		conteiner(t, 1, 3, "porta", "verde");
		t.setBlock(new BlockPos(1, 1, 1), Blocks.AIR);
		t.setBlock(new BlockPos(2, 1, 1), Blocks.AIR);
		int n = sorteios(t, new int[][] {{1, 3}, {1, 4}, {2, 3}, {2, 4}});
		t.assertTrue(n == 1, "a porta de cima sorteou " + n + " vezes (o D24: antes 0)");
		abertas(t, 1, 3, true, "o D24");
		t.succeed();
	}

	/**
	 * A PORTA ATRAVESSADA (o caso do integrador): A (x 1-2) e B (x 3-4) lado a lado, da mesma cor e frente, os dois fechados; A com a coluna
	 * x = 1 quebrada inteira. O resto de A (x = 2) dá "já revirado" e fica fechado; B sorteia UMA vez, pelo {3-4}, e abre os 4 dele.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void aPortaAtravessadaNaoSorteia(GameTestHelper t) {
		chao(t);
		conteiner(t, 1, 1, "porta", "azul");
		conteiner(t, 3, 1, "porta", "azul");
		t.setBlock(new BlockPos(1, 1, 1), Blocks.AIR);
		t.setBlock(new BlockPos(1, 2, 1), Blocks.AIR);
		t.assertTrue(sorteios(t, new int[][] {{2, 1}, {2, 2}}) == 0, "o resto de A (a quebrada) sorteou");
		int n = sorteios(t, new int[][] {{3, 1}, {4, 1}, {3, 2}, {4, 2}});
		t.assertTrue(n == 1, "B sorteou " + n + " vezes");
		abertas(t, 3, 1, true, "B");
		for (int y = 1; y <= 2; y++) {
			t.assertTrue("porta".equals(RuinasQueGuardam.valor(t.getLevel().getBlockState(t.absolutePos(new BlockPos(2, y, 1))), "parte")),
					"o resto de A abriu (a porta atravessada)");
		}
		t.succeed();
	}

	/** O espelho: B com a coluna x = 4 quebrada inteira e A intacta: o resto de B não sorteia; A sorteia UMA vez, pelo {1-2}. */
	@GameTest(template = EMPTY_STRUCTURE)
	public void aPortaAtravessadaEspelhadaNaoSorteia(GameTestHelper t) {
		chao(t);
		conteiner(t, 1, 1, "porta", "azul");
		conteiner(t, 3, 1, "porta", "azul");
		t.setBlock(new BlockPos(4, 1, 1), Blocks.AIR);
		t.setBlock(new BlockPos(4, 2, 1), Blocks.AIR);
		t.assertTrue(sorteios(t, new int[][] {{3, 1}, {3, 2}}) == 0, "o resto de B (a quebrada) sorteou");
		int n = sorteios(t, new int[][] {{2, 1}, {1, 1}, {2, 2}, {1, 2}});
		t.assertTrue(n == 1, "A sorteou " + n + " vezes");
		abertas(t, 1, 1, true, "A");
		for (int y = 1; y <= 2; y++) {
			t.assertTrue("porta".equals(RuinasQueGuardam.valor(t.getLevel().getBlockState(t.absolutePos(new BlockPos(3, y, 1))), "parte")),
					"o resto de B abriu (a porta atravessada)");
		}
		t.succeed();
	}

	// ---------------------------------------------------------------------------------------------- a 4ª onda (21/11/2026): a votação
	// Os cenários de borda da 3ª reverificação (o corpo do vizinho quebrado, os blocos postos encostados no corpo, o chão cavado debaixo
	// dele), em que a porta intacta da 3ª onda morria ou sorteava atravessada; e o pedido do integrador, o pátio inteiro da mesma cor. Cada um
	// é o caso do PortaDoConteinerTest no jogo: o Level, a marca do bloco posto (o gancho da L0) e o revirar.

	/**
	 * O item 0 (a) e o 101 (2): A (x 1-2) e B (x 3-4) lado a lado, da mesma cor; a coluna de FORA do corpo de A quebrada logo atrás da porta,
	 * (1, 1, 2) e (1, 2, 2). Na 3ª onda, B (intacto) dava "já revirado" para sempre; agora B sorteia UMA vez e abre os 4 dele, e A também.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void oCorpoDeForaDeAQuebradoNaoMataB(GameTestHelper t) {
		chao(t);
		conteiner(t, 1, 1, "porta", "azul");
		conteiner(t, 3, 1, "porta", "azul");
		t.setBlock(new BlockPos(1, 1, 2), Blocks.AIR);
		t.setBlock(new BlockPos(1, 2, 2), Blocks.AIR);
		int b = sorteios(t, new int[][] {{3, 1}, {4, 1}, {3, 2}, {4, 2}});
		t.assertTrue(b == 1, "B, intacto, sorteou " + b + " vezes (a 3ª onda: 0)");
		abertas(t, 3, 1, true, "B");
		int a = sorteios(t, new int[][] {{1, 1}, {2, 1}, {1, 2}, {2, 2}});
		t.assertTrue(a == 1, "A sorteou " + a + " vezes");
		abertas(t, 1, 1, true, "A");
		t.succeed();
	}

	/** O item 0 (a'): o D16 de lado com o túnel de 1 × 2 na coluna x = 1 de A (a porta e a fatia do corpo): B, intacto, sorteia UMA vez. */
	@GameTest(template = EMPTY_STRUCTURE)
	public void oTunelNaColunaDeANaoMataB(GameTestHelper t) {
		chao(t);
		conteiner(t, 1, 1, "porta", "azul");
		conteiner(t, 3, 1, "porta", "azul");
		t.assertTrue(sorteios(t, new int[][] {{1, 1}}) == 1, "a porta de A não sorteou");
		for (int y = 1; y <= 2; y++) {
			t.setBlock(new BlockPos(1, y, 1), Blocks.AIR);
			t.setBlock(new BlockPos(1, y, 2), Blocks.AIR);
		}
		int n = sorteios(t, new int[][] {{3, 1}, {4, 1}, {3, 2}, {4, 2}});
		t.assertTrue(n == 1, "B, intacto, sorteou " + n + " vezes (a 3ª onda: 0)");
		abertas(t, 3, 1, true, "B");
		t.succeed();
	}

	/** O jogador de teste virado para o sul: o bloco de contêiner que ele põe fica virado para o norte (o Conteiner), a frente de A e B. */
	private static Player jogadorParaOSul(GameTestHelper t) {
		Player jogador = t.makeMockPlayer();
		jogador.setYRot(0.0F);
		return jogador;
	}

	/**
	 * O item 0 (b) e o item 3 (a): o jogador põe 2 blocos de contêiner encostados no corpo de A, sozinho, nas 2 alturas, pelo caminho do item
	 * (o lado azul virado para o norte: a mesma classe de A, o pior caso). Na 3ª onda, A dava "já revirado" nos 4 blocos; agora sorteia UMA vez.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void doisBlocosPostosEncostadosNaoMatamAPorta(GameTestHelper t) {
		chao(t);
		conteiner(t, 1, 1, "porta", "azul");
		Player jogador = jogadorParaOSul(t);
		Block conteiner = bloco("conteiner");
		for (int y = 1; y <= 2; y++) {
			BlockPos posto = porPelaMao(t, jogador, conteiner, new BlockPos(2, y, 2), Direction.EAST);
			t.assertTrue(Vasculhar.jaVasculhado(t.getLevel(), posto), "o bloco posto em " + posto + " não nasceu marcado");
			t.assertTrue(t.getLevel().getBlockState(posto).getValue(HorizontalDirectionalBlock.FACING) == Direction.NORTH, "o bloco posto em "
					+ posto + " não ficou virado para o norte");
		}
		int n = sorteios(t, new int[][] {{1, 1}, {2, 1}, {1, 2}, {2, 2}});
		t.assertTrue(n == 1, "A sorteou " + n + " vezes com os 2 blocos postos (a 3ª onda: 0)");
		abertas(t, 1, 1, true, "A");
		t.succeed();
	}

	/**
	 * Os blocos postos NÃO VOTAM (a marca): A sozinho, e o jogador põe blocos de contêiner da mesma classe nas DUAS pontas de cada fatia do
	 * corpo, nas 2 alturas (x = 0 e x = 3, z de 2 a 6: 20 blocos). Sem a marca, as 10 leituras do corpo votariam contra a porta de A (o trecho
	 * de 4, deslocado de 1) e ela daria "já revirado"; com a marca, eles nem entram, e A sorteia UMA vez.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void osBlocosPostosNaoVotam(GameTestHelper t) {
		chao(t);
		conteiner(t, 1, 1, "porta", "azul");
		Player jogador = jogadorParaOSul(t);
		Block conteiner = bloco("conteiner");
		for (int z = 2; z <= 6; z++) {
			for (int y = 1; y <= 2; y++) {
				porPelaMao(t, jogador, conteiner, new BlockPos(1, y, z), Direction.WEST);
				porPelaMao(t, jogador, conteiner, new BlockPos(2, y, z), Direction.EAST);
			}
		}
		int n = sorteios(t, new int[][] {{2, 2}, {1, 1}, {2, 1}, {1, 2}});
		t.assertTrue(n == 1, "A sorteou " + n + " vezes com os 20 blocos postos");
		abertas(t, 1, 1, true, "A");
		t.succeed();
	}

	/**
	 * O item 3 (a): A e B lado a lado; a coluna de FORA do corpo de B quebrada logo atrás da porta, (4, 1, 2) e (4, 2, 2). A, intacto, sorteia
	 * UMA vez (a 3ª onda: 0); B também.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void oCorpoDeForaDeBQuebradoNaoMataA(GameTestHelper t) {
		chao(t);
		conteiner(t, 1, 1, "porta", "azul");
		conteiner(t, 3, 1, "porta", "azul");
		t.setBlock(new BlockPos(4, 1, 2), Blocks.AIR);
		t.setBlock(new BlockPos(4, 2, 2), Blocks.AIR);
		int a = sorteios(t, new int[][] {{1, 1}, {2, 1}, {1, 2}, {2, 2}});
		t.assertTrue(a == 1, "A, intacto, sorteou " + a + " vezes (a 3ª onda: 0)");
		abertas(t, 1, 1, true, "A");
		int b = sorteios(t, new int[][] {{3, 1}, {4, 1}, {3, 2}, {4, 2}});
		t.assertTrue(b == 1, "B sorteou " + b + " vezes");
		abertas(t, 3, 1, true, "B");
		t.succeed();
	}

	/** Os 8 blocos de A (x 1-2) e B (x 3-4), lado a lado em y 1-2, a começar pelos 2 do meio de baixo, onde o atravessado {2-3} cairia. */
	private static final int[][] A_E_B_PELO_MEIO = {{2, 1}, {3, 1}, {1, 1}, {4, 1}, {1, 2}, {2, 2}, {3, 2}, {4, 2}};

	/**
	 * O item 3 (b) e o 101 (1), a atravessada pelo corpo: A e B da mesma cor; as duas colunas de fora do corpo quebradas na MESMA altura,
	 * (1, 1, 2) e (4, 1, 2). Na 3ª onda o 1º clique, em (2, 1), sorteava o quadrado {2-3}; agora cada porta sorteia UMA vez, pelo seu
	 * quadrado, e nenhuma fica aberta pela metade.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void osDoisCorposDeForaNaMesmaAlturaNuncaAtravessam(GameTestHelper t) {
		chao(t);
		conteiner(t, 1, 1, "porta", "azul");
		conteiner(t, 3, 1, "porta", "azul");
		t.setBlock(new BlockPos(1, 1, 2), Blocks.AIR);
		t.setBlock(new BlockPos(4, 1, 2), Blocks.AIR);
		int n = sorteios(t, A_E_B_PELO_MEIO);
		t.assertTrue(n == 2, "as duas portas sortearam " + n + " vezes, e não 2 (a 3ª onda: o atravessado)");
		abertas(t, 1, 1, true, "A");
		abertas(t, 3, 1, true, "B");
		t.succeed();
	}

	/** O mesmo, com dois blocos postos pelo jogador nas pontas da fileira do corpo, (0, 1, 2) e (5, 1, 2): cada porta sorteia UMA vez. */
	@GameTest(template = EMPTY_STRUCTURE)
	public void osDoisPostosNasPontasNuncaAtravessam(GameTestHelper t) {
		chao(t);
		conteiner(t, 1, 1, "porta", "azul");
		conteiner(t, 3, 1, "porta", "azul");
		Player jogador = jogadorParaOSul(t);
		porPelaMao(t, jogador, bloco("conteiner"), new BlockPos(1, 1, 2), Direction.WEST);
		porPelaMao(t, jogador, bloco("conteiner"), new BlockPos(4, 1, 2), Direction.EAST);
		int n = sorteios(t, A_E_B_PELO_MEIO);
		t.assertTrue(n == 2, "as duas portas sortearam " + n + " vezes, e não 2 (a 3ª onda: o atravessado)");
		abertas(t, 1, 1, true, "A");
		abertas(t, 3, 1, true, "B");
		t.succeed();
	}

	/**
	 * Os itens 1 (c), 4 e 5: o CHÃO cavado debaixo do corpo. O chão tem 2 de fundo (a pedra em y = 0 e y = 1) e os contêineres começam em
	 * y = 2; o buraco é o (x, 1, 2), logo debaixo da 1ª fatia do corpo. O contêiner sozinho (x 1-2), com as 2 colunas cavadas, sorteia UMA vez
	 * (a 3ª onda: 0, a base caía no buraco). A pilha de 2 da mesma cor (x 4-5), com a coluna x = 4 cavada e o 1º clique em (4, 3), sorteia 2
	 * vezes, uma por porta (a 3ª onda: 1, o quadrado {y 3-4} atravessado).
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void oChaoCavadoDebaixoDoCorpoNaoMudaNada(GameTestHelper t) {
		for (int x = 0; x < 8; x++) {
			for (int z = 0; z < 8; z++) {
				t.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
				t.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
			}
		}
		conteiner(t, 1, 2, "porta", "azul");
		t.setBlock(new BlockPos(1, 1, 2), Blocks.AIR);
		t.setBlock(new BlockPos(2, 1, 2), Blocks.AIR);
		int sozinho = sorteios(t, new int[][] {{1, 2}, {2, 2}, {1, 3}, {2, 3}});
		t.assertTrue(sozinho == 1, "o contêiner sozinho, com o chão cavado, sorteou " + sozinho + " vezes (a 3ª onda: 0)");
		abertas(t, 1, 2, true, "o sozinho");
		conteiner(t, 4, 2, "porta", "azul");
		conteiner(t, 4, 4, "porta", "azul");
		t.setBlock(new BlockPos(4, 1, 2), Blocks.AIR);
		int pilha = sorteios(t, new int[][] {{4, 3}, {5, 3}, {4, 4}, {5, 4}, {4, 2}, {5, 2}, {4, 5}, {5, 5}});
		t.assertTrue(pilha == 2, "a pilha, com o chão cavado, sorteou " + pilha + " vezes, e não 2 (a 3ª onda: 1, o atravessado)");
		abertas(t, 4, 2, true, "a pilha, a de baixo");
		abertas(t, 4, 4, true, "a pilha, a de cima");
		t.succeed();
	}

	/**
	 * A variante do item 5: a pilha de 2 da mesma cor com o corpo de baixo trocado por terra logo atrás da porta, (1, 1, 2) e (2, 1, 2). Com o
	 * 1º clique em (1, 2), cada porta sorteia UMA vez (a 3ª onda: a base parava na terra, e o {y 2-3} atravessado sorteava).
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void aPilhaComOCorpoDeBaixoTrocadoPorTerraNuncaAtravessa(GameTestHelper t) {
		chao(t);
		conteiner(t, 1, 1, "porta", "azul");
		conteiner(t, 1, 3, "porta", "azul");
		t.setBlock(new BlockPos(1, 1, 2), Blocks.DIRT);
		t.setBlock(new BlockPos(2, 1, 2), Blocks.DIRT);
		int n = sorteios(t, new int[][] {{1, 2}, {2, 2}, {1, 3}, {2, 3}, {1, 1}, {2, 1}, {1, 4}, {2, 4}});
		t.assertTrue(n == 2, "a pilha com a terra sorteou " + n + " vezes, e não 2 (a 3ª onda: 1, o atravessado)");
		abertas(t, 1, 1, true, "a de baixo");
		abertas(t, 1, 3, true, "a de cima");
		t.succeed();
	}

	/**
	 * O pedido do integrador (a 4ª onda): o PÁTIO inteiro, como a geração o faz, as 2 fileiras da mesma cor encostadas, em pilhas de 2, nada
	 * quebrado (a votação não pode matar o caso comum). Os 16 blocos clicados a partir dos 4 do meio, onde as 4 portas se encostam: 4
	 * sorteios, um por porta, e cada uma abre só os seus 4.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void oPatioInteiroDaMesmaCorSorteiaUmaVezCadaPorta(GameTestHelper t) {
		chao(t);
		conteiner(t, 1, 1, "porta", "azul");
		conteiner(t, 3, 1, "porta", "azul");
		conteiner(t, 1, 3, "porta", "azul");
		conteiner(t, 3, 3, "porta", "azul");
		int n = sorteios(t, new int[][] {{2, 2}, {3, 2}, {2, 3}, {3, 3}, {1, 1}, {4, 1}, {1, 4}, {4, 4}, {2, 1}, {3, 1}, {1, 2}, {4, 2}, {1, 3},
				{4, 3}, {2, 4}, {3, 4}});
		t.assertTrue(n == 4, "o pátio da mesma cor sorteou " + n + " vezes, e não 4 (uma por porta)");
		abertas(t, 1, 1, true, "embaixo à esquerda");
		abertas(t, 3, 1, true, "embaixo à direita");
		abertas(t, 1, 3, true, "em cima à esquerda");
		abertas(t, 3, 3, true, "em cima à direita");
		t.succeed();
	}

	/**
	 * O CACHE DAS FORMAS DA PecaDaRua3 (a revisão independente de 21/11/2026, o achado 1 confirmado pelo cético; a reverificação: em TODOS
	 * os estados): em toda PecaDaRua3 do registro (o porta_objetos e as outras), cada estado guarda no máximo uma forma (a 1ª chamada põe uma;
	 * as outras 9, nenhuma), o estado padrão aguenta 1.000 chamadas sem pôr outra, e o cache nunca passa do número de estados da peça. Antes,
	 * nas 15 peças cuja forma faz a caixa na hora, cada chamada punha uma forma nova (a lógica de agora, sem o jogo, é o CacheDeFormasTest).
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void oCacheDasFormasNaoCresce(GameTestHelper t) {
		ServerLevel level = t.getLevel();
		int pecas = 0;
		int estados = 0;
		for (Block b : BuiltInRegistries.BLOCK) {
			if (!(b instanceof PecaDaRua3 peca)) {
				continue;
			}
			pecas++;
			ResourceLocation id = BuiltInRegistries.BLOCK.getKey(b);
			for (BlockState estado : peca.getStateDefinition().getPossibleStates()) {
				estados++;
				int antes = peca.formasGuardadas();
				peca.getShape(estado, level, BlockPos.ZERO, CollisionContext.empty());
				int depoisDaPrimeira = peca.formasGuardadas();
				for (int i = 0; i < 9; i++) {
					peca.getShape(estado, level, BlockPos.ZERO, CollisionContext.empty());
				}
				int depois = peca.formasGuardadas();
				t.assertTrue(depoisDaPrimeira - antes <= 1, id + " " + estado + ": a 1ª chamada pôs " + (depoisDaPrimeira - antes) + " formas");
				t.assertTrue(depois == depoisDaPrimeira, id + " " + estado + ": as chamadas seguintes puseram " + (depois - depoisDaPrimeira)
						+ " formas no cache (o vazamento)");
			}
			BlockState padrao = peca.defaultBlockState();
			int antes = peca.formasGuardadas();
			for (int i = 0; i < 1000; i++) {
				peca.getShape(padrao, level, BlockPos.ZERO, CollisionContext.empty());
			}
			t.assertTrue(peca.formasGuardadas() == antes, id + ": 1.000 getShape do estado padrão puseram " + (peca.formasGuardadas() - antes)
					+ " formas no cache");
			t.assertTrue(peca.formasGuardadas() <= peca.getStateDefinition().getPossibleStates().size(), id + ": " + peca.formasGuardadas()
					+ " formas no cache, mais que os estados");
		}
		t.assertTrue(pecas >= 60, "poucas PecaDaRua3 no registro: " + pecas);
		t.assertTrue(bloco("porta_objetos") instanceof PecaDaRua3, "o porta_objetos não é uma PecaDaRua3");
		DevilsDenRuinas.LOGGER.info("[medida] o cache das formas: {} PecaDaRua3, {} estados, cada um com no máximo uma forma", pecas, estados);
		t.succeed();
	}
}
