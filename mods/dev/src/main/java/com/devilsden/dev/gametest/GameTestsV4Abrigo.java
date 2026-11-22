package com.devilsden.dev.gametest;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.devilsden.criaturas.DevilsDenCriaturas;
import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.entidade.EventosDaCriatura;
import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.entidade.Ordem;
import com.devilsden.criaturas.entidade.Visao;
import com.devilsden.criaturas.genoma.Genoma;
import com.devilsden.criaturas.genoma.Genomas;
import com.devilsden.criaturas.goals.abrigo.EstadoDoAbrigo;
import com.devilsden.criaturas.goals.abrigo.Fogueiras;
import com.devilsden.criaturas.goals.abrigo.LenhaDaFogueira;
import com.devilsden.criaturas.goals.abrigo.LugaresDeSair;
import com.devilsden.criaturas.goals.abrigo.MarcaDoPosto;
import com.devilsden.criaturas.goals.abrigo.MarcasDoChunk;
import com.devilsden.criaturas.goals.abrigo.MetasDoAbrigo;
import com.devilsden.criaturas.goals.abrigo.PonteDaEntidade;
import com.devilsden.criaturas.goals.abrigo.SonsDoAbrigo;
import com.devilsden.criaturas.goals.abrigo.TempoDeRoer;
import com.devilsden.criaturas.goals.caca.JeitoDaCaca;
import com.devilsden.criaturas.goals.caca.NumerosDaCaca;
import com.devilsden.criaturas.navegacao.AvaliadorDaCriatura;
import com.devilsden.criaturas.navegacao.CustosDoCaminho;
import com.devilsden.criaturas.navegacao.FontesDeCalor;
import com.devilsden.criaturas.navegacao.NavegacaoDaCriatura;
import com.devilsden.criaturas.navegacao.NavegacaoDoChao;
import com.devilsden.criaturas.navegacao.NavegacaoQueEscala;
import com.devilsden.criaturas.som.QuebraCalada;
import com.devilsden.nucleo.som.Material;
import com.devilsden.nucleo.som.SonsDosMateriais;
import com.mojang.authlib.GameProfile;

import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.fabricmc.fabric.impl.attachment.AttachmentSerializingImpl;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.entity.decoration.PaintingVariants;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.storage.ChunkSerializer;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Os GameTests da V4, pacote 2: o abrigo (a lista {@code docs/design/estudos/alpha-jogavel/lista-v4-abrigo.md}). A família
 * dev-gt-v4-abrigo: SÓ o pacote 2 da V4 escreve aqui (o pacote 1, a caça, escreve na GameTestsV4).
 * <p>
 * A regra do integrador (20/11/2026 ~02:35): com as metas da caça, cada criatura de GameTest caça qualquer jogador em sobrevivência perto
 * dela; por isso cada teste que tem criatura vai num LOTE PRÓPRIO ({@code batch}), e os sem criatura no lote {@code v4a_sem_criatura}. Cada
 * teste tira do mundo o que pôs (a criatura e o jogador), também no fim do tempo (o {@link #aoFim}).
 * <p>
 * O chão do mundo plano dos testes (o y -1 relativo, a grama) é o "gerado"; o que o teste põe com {@link #por} e {@code posto} verdadeiro
 * leva a marca do posto (o mesmo que o jogador pôr: o caminho do item está no {@link #oAnexoGravaOPostoEApagaOQuebrado}). A noite N vai pela
 * ponte provisória ({@code PonteDaEntidade.definirNoite}; no merge com o pacote 1, o {@code setNoite} da entidade).
 * <p>
 * O TAMANHO (a ressalva do 6º expresso, 20/11/2026): o genoma da V2 sorteia a escala de 0,70 a 1,40 (a largura de 0,63 a 0,89, no teto
 * {@code Genoma.LARGURA_MAXIMA} desde 22/11/2026, antes 0,99; a altura rastejando de 0,875 a 1,75). O teste cuja geometria tem uma premissa
 * de tamanho (a porta, o buraco e o corredor de 1 bloco de largura; o túnel e o alçapão de 1 bloco de altura; a medida rente à lava por
 * coluna) escolhe a semente pelo corpo ({@link #sementeDeTamanho}); os outros valem para qualquer corpo. Cada criatura anota o tamanho no
 * log ({@code [medida] a criatura}).
 * <p>
 * O SOL (a regra do integrador, 20/11/2026 ~03:35): com o pacote 1, ela se enterra fora da faixa da noite com o céu à vista; o mundo do
 * GameTest é de dia. Cada teste com criatura põe a meia-noite ({@code setDayTime(18000)}, no {@link #arena}) no lote só dele e devolve o
 * relógio de antes no fim.
 * <p>
 * Rodam no trem, depois do build ({@code gradlew.bat :dev:runGametest}), e no cliente de teste pelo {@code /test runall gametestsv4abrigo}
 * (o roteiro {@code alpha-v4p2}).
 */
public class GameTestsV4Abrigo implements FabricGameTest {
	private static final BlockState PEDREGULHO = Blocks.COBBLESTONE.defaultBlockState();
	private static final BlockState TERRA = Blocks.DIRT.defaultBlockState();
	private static final BlockState PEDRA = Blocks.STONE.defaultBlockState();

	// ---------------------------------------------------------------- os ajudantes

	/**
	 * O chão gerado da arena (a grama sobre 2 de terra) e o ar em cima, de (x0, z0) a (x1, z1). O mundo plano do trem já é assim; no cliente de
	 * teste (o {@code /test runall} num mundo do Devils Den), a limpeza do jogo põe ar até 3 blocos embaixo da estrutura
	 * ({@code StructureUtils.java:276-297}: as camadas planas só no fundo do mundo), e a arena ficaria num buraco.
	 */
	static void chao(GameTestHelper a, int x0, int z0, int x1, int z1) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				a.setBlock(new BlockPos(x, -3, z), Blocks.DIRT);
				a.setBlock(new BlockPos(x, -2, z), Blocks.DIRT);
				a.setBlock(new BlockPos(x, -1, z), Blocks.GRASS_BLOCK);
				for (int y = 0; y <= 3; y++) {
					a.setBlock(new BlockPos(x, y, z), Blocks.AIR);
				}
			}
		}
	}

	/** O relógio de antes da noite posta pela {@link #arena} (volta no {@link #tirar}). */
	private static Long diaAntes;

	/**
	 * A arena das criaturas (cada uma no seu lote: nenhum teste ao lado ao mesmo tempo): o chão e a NOITE (a regra do integrador, 20/11/2026
	 * ~03:35: com o sol do pacote 1, fora da faixa da noite e com o céu à vista ela se enterra e sai do mundo; o mundo do GameTest é de dia).
	 * O relógio de antes volta quando o teste tira o que pôs.
	 */
	static void arena(GameTestHelper a) {
		arena(a, -8, -8, 16, 24);
	}

	/** A arena com o chão de (x0, z0) a (x1, z1) (os testes da PROCURA longe dele, a dezenas de blocos). */
	static void arena(GameTestHelper a, int x0, int z0, int x1, int z1) {
		ServerLevel level = a.getLevel();
		if (diaAntes == null) {
			diaAntes = level.getDayTime();
		}
		level.setDayTime(18_000L);
		chao(a, x0, z0, x1, z1);
	}

	/**
	 * Uma caixa fechada em volta de (cx, 0, cz): o vão de (2 × meio - 1)² e 2 de altura, as paredes e o teto do bloco dado. Com {@code meio} 3,
	 * a parede fica a 3 blocos do meio: de fora, o olho dela fica a mais de 3 blocos do dele (o faro da V5-p2 não o pega através da parede).
	 */
	static void caixa(GameTestHelper a, int cx, int cz, int meio, BlockState parede, boolean posto) {
		for (int dx = -meio; dx <= meio; dx++) {
			for (int dz = -meio; dz <= meio; dz++) {
				for (int dy = 0; dy <= 2; dy++) {
					boolean borda = Math.abs(dx) == meio || Math.abs(dz) == meio || dy == 2;
					if (borda) {
						por(a, cx + dx, dy, cz + dz, parede, posto);
					} else {
						a.setBlock(new BlockPos(cx + dx, dy, cz + dz), Blocks.AIR);
					}
				}
			}
		}
	}

	/** Nenhum item solto no chão perto de (cx, cz) (a fogueira quebrada solta o carvão; a tocha sem apoio cai como item). */
	static void nenhumItemCaiu(GameTestHelper a, int cx, int cz) {
		AABB perto = new AABB(a.absolutePos(new BlockPos(cx - 6, -2, cz - 6))).minmax(new AABB(a.absolutePos(new BlockPos(cx + 6, 12, cz + 6))));
		for (ItemEntity item : a.getLevel().getEntitiesOfClass(ItemEntity.class, perto)) {
			a.fail("caiu no chão um item (" + item.getItem() + ") em " + item.blockPosition().toShortString());
		}
	}

	/** Nenhuma tocha (o item) solta no chão perto de (cx, cz): a tocha que perde o apoio cai como item. */
	static void nenhumaTochaCaiu(GameTestHelper a, int cx, int cz) {
		AABB perto = new AABB(a.absolutePos(new BlockPos(cx - 6, -2, cz - 6))).minmax(new AABB(a.absolutePos(new BlockPos(cx + 6, 8, cz + 6))));
		for (ItemEntity item : a.getLevel().getEntitiesOfClass(ItemEntity.class, perto)) {
			a.assertFalse(item.getItem().is(Items.TORCH), "uma tocha caiu no chão em " + item.blockPosition().toShortString());
		}
	}

	/** Põe o bloco (relativo); com {@code posto}, marca como posto pelo jogador. */
	static void por(GameTestHelper a, int x, int y, int z, BlockState s, boolean posto) {
		BlockPos rel = new BlockPos(x, y, z);
		a.setBlock(rel, s);
		if (posto) {
			MarcaDoPosto.marcar(a.getLevel(), a.absolutePos(rel), s.getBlock());
		}
	}

	/** Um cômodo: o vão de 3 × 3 × 3 em volta de (cx, 0, cz), as paredes e o teto do bloco dado. */
	static void comodo(GameTestHelper a, int cx, int cz, BlockState parede, boolean posto) {
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				for (int dy = 0; dy <= 3; dy++) {
					boolean borda = Math.abs(dx) == 2 || Math.abs(dz) == 2 || dy == 3;
					if (borda) {
						por(a, cx + dx, dy, cz + dz, parede, posto);
					} else {
						a.setBlock(new BlockPos(cx + dx, dy, cz + dz), Blocks.AIR);
					}
				}
			}
		}
	}

	/** O jogador de teste em sobrevivência (a V0) no ponto relativo, olhando para o sul (+z). */
	static ServerPlayer jogador(GameTestHelper a, double x, double y, double z) {
		ServerPlayer j = GameTestsV0.jogadorEmSobrevivencia(a);
		// as mãos vazias: no mundo do Devils Den (o /test runall no cliente), o kit da 1ª noite da V5 põe 4 tochas na mão ao entrar, e a luz
		// na mão perto da brecha a faz trocar de parede (a regra é do abrigo; o teste é sem luz na mão, salvo se ele mesmo a puser)
		j.getInventory().clearContent();
		BlockPos o = a.absolutePos(BlockPos.ZERO);
		j.moveTo(o.getX() + x, o.getY() + y, o.getZ() + z, 0.0F, 0.0F);
		j.setYHeadRot(0.0F);
		return j;
	}

	/** Uma criatura (a semente antes do addFreshEntity, a V0) com a noite N. */
	static CriaturaDoVirus criatura(GameTestHelper a, int x, int y, int z, long semente, int noite) {
		CriaturaDoVirus c = GameTestsV0.criatura(a, new BlockPos(x, y, z), semente);
		PonteDaEntidade.definirNoite(c, noite);
		medida(String.format(Locale.ROOT, "a criatura %x: a largura %.2f, a altura %.2f, escala %b", semente, c.getBbWidth(), c.getBbHeight(),
				c.genoma().escalador()));
		return c;
	}

	/**
	 * A 1ª semente de {@code base} em diante cujo corpo cabe na geometria do teste: a largura SEM o teto ({@link #larguraSemTeto}) abaixo de
	 * {@code larguraMax} (a porta e o corredor de 1 bloco) e a altura rastejando acima de {@code alturaMin} (o alçapão na altura da cabeça),
	 * sem o gene de escalar. O genoma da V2 (20/11/2026) sorteia a escala de 0,70 a 1,40: a largura de 0,63 a 0,89 (o teto
	 * Genoma.LARGURA_MAXIMA desde 22/11/2026, antes 0,99: toda escala passa no vão de 1 bloco; na porta ABERTA também, porque a folha aberta
	 * não a segura: o PortaAbertaMixin) e a altura rastejando de 0,875 a 1,75 (a baixa passa por baixo do alçapão; abaixo da escala 0,8 ela
	 * cabe no túnel de 1).
	 */
	static long sementeDeTamanho(long base, double larguraMax, double alturaMin) {
		for (long s = base; ; s++) {
			Genoma g = Genomas.sortear(s);
			if (larguraSemTeto(g) < larguraMax && g.altura(false) > alturaMin && !g.escalador()) {
				return s;
			}
		}
	}

	static void cacar(CriaturaDoVirus c, LivingEntity alvo) {
		c.setTarget(alvo);
		c.ordenar(Ordem.CACAR);
	}

	/** Tira do mundo o que o teste pôs (a criatura sai, o jogador de teste sai da lista). */
	static void tirar(GameTestHelper a, Entity... quem) {
		for (Entity e : quem) {
			if (e instanceof ServerPlayer j) {
				if (!j.isRemoved()) {
					GameTestsV0.remover(a, j);
				}
			} else if (e != null && !e.isRemoved()) {
				e.discard();
			}
		}
		if (diaAntes != null) {
			a.getLevel().setDayTime(diaAntes);
			diaAntes = null;
		}
	}

	/** No fim do tempo (o teste que falhou), tira do mundo o que pôs: nenhuma criatura sobra para caçar o jogador de outro lote. */
	static void aoFim(GameTestHelper a, int timeout, Entity... quem) {
		a.runAfterDelay(timeout - 2, () -> tirar(a, quem));
	}

	static void medida(String texto) {
		DevilsDenCriaturas.LOGGER.info("[medida] {}", texto);
	}

	// ---------------------------------------------------------------- A. a navegação

	/** A navegação é a nossa (o avaliador do calor e da luz), a de quem escala é a da aranha, e os custos do fogo são os do pedido. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_navegacao")
	public void aNavegacaoEhANossa(GameTestHelper a) {
		arena(a);
		CriaturaDoVirus c = criatura(a, 2, 0, 2, 0x4A01L, 2);
		try {
			ajudarNavegacao(a, c);
		} finally {
			// a higiene dos GameTests (22/11/2026): se a conta da navegação falhar, a criatura não fica solta para caçar em outro lote
			tirar(a, c);
		}
		a.succeed();
	}

	private static void ajudarNavegacao(GameTestHelper a, CriaturaDoVirus c) {
		a.assertTrue(c.getNavigation() instanceof NavegacaoDaCriatura.ComCalor, "a navegação não é a nossa: " + c.getNavigation());
		a.assertTrue(NavegacaoDaCriatura.avaliador(c) != null && !NavegacaoDaCriatura.avaliador(c).modoBrecha(), "o avaliador");
		PathNavigation chao = NavegacaoDaCriatura.criar(c, a.getLevel(), false);
		PathNavigation escala = NavegacaoDaCriatura.criar(c, a.getLevel(), true);
		a.assertTrue(chao instanceof NavegacaoDoChao, "a do chão: " + chao);
		a.assertTrue(escala instanceof NavegacaoQueEscala, "a de quem escala: " + escala);
		a.assertTrue(c.getPathfindingMalus(BlockPathTypes.LAVA) < 0.0F, "ela pisa na lava");
		a.assertTrue(c.getPathfindingMalus(BlockPathTypes.DAMAGE_FIRE) < 0.0F, "ela pisa no fogo e no magma");
		a.assertTrue(c.getPathfindingMalus(BlockPathTypes.DANGER_FIRE) == 0.0F, "o vizinho do fogo custa (a bolha)");
		int teto = (int) Math.floor(c.getAttributeValue(Attributes.FOLLOW_RANGE) * 16.0);
		a.assertTrue(teto == 768, "o teto de nós: " + teto);
	}

	// ---------------------------------------------------------------- C. a marca do posto (o item do jogador de verdade)

	/**
	 * O anexo grava o posto e apaga o quebrado: o jogador põe pelo item (o mesmo caminho do clique: o useItemOn), a porta marca as duas
	 * metades, o bloco gerado não tem marca, o quebrado pelo jogador perde a marca; e o chunk gravado ({@code ChunkSerializer.write}, o
	 * mesmo do sair do chunk) leva o anexo, que volta igual na leitura.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_sem_criatura", timeoutTicks = 100)
	public void oAnexoGravaOPostoEApagaOQuebrado(GameTestHelper a) {
		chao(a, -2, -3, 10, 10);
		ServerLevel level = a.getLevel();
		ServerPlayer j = jogador(a, 1.5, 0, 1.5);
		aoFim(a, 100, j);
		// o pedregulho pelo item, na face de cima da grama em (3, -1, 3)
		BlockPos chao = a.absolutePos(new BlockPos(3, -1, 3));
		ItemStack pedras = new ItemStack(Items.COBBLESTONE, 4);
		j.setItemInHand(InteractionHand.MAIN_HAND, pedras);
		InteractionResult r = j.gameMode.useItemOn(j, level, pedras, InteractionHand.MAIN_HAND,
				new BlockHitResult(Vec3.atCenterOf(chao).add(0.0, 0.5, 0.0), Direction.UP, chao, false));
		BlockPos posta = chao.above();
		a.assertTrue(r.consumesAction() && level.getBlockState(posta).is(Blocks.COBBLESTONE), "o jogador não pôs o pedregulho: " + r);
		a.assertTrue(MarcaDoPosto.posto(level, posta), "o pedregulho posto pelo jogador não ficou marcado");
		// a porta: as duas metades
		BlockPos chao2 = a.absolutePos(new BlockPos(5, -1, 2));
		ItemStack porta = new ItemStack(Items.OAK_DOOR, 1);
		j.setItemInHand(InteractionHand.MAIN_HAND, porta);
		j.gameMode.useItemOn(j, level, porta, InteractionHand.MAIN_HAND,
				new BlockHitResult(Vec3.atCenterOf(chao2).add(0.0, 0.5, 0.0), Direction.UP, chao2, false));
		a.assertTrue(level.getBlockState(chao2.above()).is(Blocks.OAK_DOOR), "a porta não entrou");
		a.assertTrue(MarcaDoPosto.posto(level, chao2.above()) && MarcaDoPosto.posto(level, chao2.above(2)), "a porta: as duas metades");
		// o gerado: sem marca
		por(a, 6, 0, 6, PEDREGULHO, false);
		a.assertFalse(MarcaDoPosto.posto(level, a.absolutePos(new BlockPos(6, 0, 6))), "o bloco gerado ficou marcado");
		// o quebrado pelo jogador: sem marca
		a.assertTrue(j.gameMode.destroyBlock(posta), "o jogador não quebrou o pedregulho");
		a.assertFalse(MarcaDoPosto.posto(level, posta), "o quebrado ficou marcado");
		// o sair e voltar ao chunk: o chunk gravado leva o anexo e o lido o devolve
		LevelChunk chunk = level.getChunkAt(chao2.above());
		int antes = MarcaDoPosto.quantos(chunk);
		CompoundTag gravado = ChunkSerializer.write(level, chunk);
		a.assertTrue(gravado.contains(AttachmentTarget.NBT_ATTACHMENT_KEY), "o chunk gravado não leva o anexo (o setUnsaved?)");
		IdentityHashMap<AttachmentType<?>, Object> lidos = AttachmentSerializingImpl.deserializeAttachmentData(gravado.copy());
		MarcasDoChunk deVolta = lidos == null ? null : (MarcasDoChunk) lidos.get(MarcaDoPosto.TIPO);
		a.assertTrue(deVolta != null && deVolta.tamanho() == antes, "a marca não voltou do chunk gravado: " + antes + " antes");
		a.assertTrue(deVolta.bloco(chao2.above().asLong()) != null && deVolta.bloco(posta.asLong()) == null, "a marca voltou outra");
		// o setUnsaved de cada mudança de marca (a revisão independente, 21/11/2026): o "chunk para salvar" de antes era verdadeiro por
		// construção (o próprio teste muda blocos no chunk, e só o ChunkMap.save limpa a bandeira, ChunkMap.java:814). Agora a bandeira sai
		// antes de cada mudança de marca SEM mudança de bloco, e tem de voltar
		BlockPos solta = a.absolutePos(new BlockPos(8, 0, 8));
		LevelChunk chunkDaSolta = level.getChunkAt(solta);
		chunkDaSolta.setUnsaved(false);
		MarcaDoPosto.marcar(level, solta, Blocks.COBBLESTONE);
		a.assertTrue(chunkDaSolta.isUnsaved(), "o marcar não pôs o chunk para salvar");
		chunkDaSolta.setUnsaved(false);
		MarcaDoPosto.desmarcar(level, solta);
		a.assertTrue(chunkDaSolta.isUnsaved(), "o desmarcar não pôs o chunk para salvar");
		// a marca velha que a leitura apaga: o bloco posto troca sem o jogador (o /setblock, o pistão), e só o posto() muda a marca
		por(a, 8, 0, 8, PEDREGULHO, true);
		a.setBlock(new BlockPos(8, 0, 8), Blocks.DIRT);
		int comAVelha = MarcaDoPosto.quantos(chunkDaSolta);
		chunkDaSolta.setUnsaved(false);
		a.assertFalse(MarcaDoPosto.posto(level, solta), "a marca velha valeu para outro bloco");
		a.assertTrue(MarcaDoPosto.quantos(chunkDaSolta) == comAVelha - 1, "a marca velha não saiu do anexo: " + comAVelha + " antes");
		a.assertTrue(chunkDaSolta.isUnsaved(), "a marca velha saiu sem pôr o chunk para salvar");
		medida(String.format(Locale.ROOT, "o anexo do chunk com %d posições voltou igual", antes));
		tirar(a, j);
		a.succeed();
	}

	// ---------------------------------------------------------------- B. a fogueira que queima lenha

	/** Acesa, queima (3 a 6 min na 1ª vez); sem lenha, apaga; a tora soma 2 a 4 min; o teto de 12 a 15 min; cheia, recusa sem gastar. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_sem_criatura", timeoutTicks = 120)
	public void aFogueiraQueimaLenha(GameTestHelper a) {
		chao(a, -2, -3, 10, 10);
		ServerLevel level = a.getLevel();
		BlockPos f = a.absolutePos(new BlockPos(4, 0, 4));
		a.setBlock(new BlockPos(4, 0, 4), Blocks.CAMPFIRE.defaultBlockState());
		ServerPlayer j = jogador(a, 1.5, 0, 1.5);
		aoFim(a, 120, j);
		a.runAfterDelay(2, () -> {
			int lenha = Fogueiras.lenha(level, f);
			a.assertTrue(lenha >= Fogueiras.ACESA_MIN - 5 && lenha <= Fogueiras.ACESA_MAX, "a 1ª lenha fora de 3 a 6 min: " + lenha);
			Fogueiras.definirLenha(level, f, 20);
		});
		a.runAfterDelay(30, () -> {
			a.assertFalse(CampfireBlock.isLitCampfire(level.getBlockState(f)), "a fogueira sem lenha não apagou");
			a.assertTrue(Fogueiras.lenha(level, f) == 0, "a lenha não zerou: " + Fogueiras.lenha(level, f));
			// a tora soma, apagada
			ItemStack toras = new ItemStack(Items.OAK_LOG, 3);
			j.setItemInHand(InteractionHand.MAIN_HAND, toras);
			usar(j, level, f, toras);
			int lenha = Fogueiras.lenha(level, f);
			a.assertTrue(lenha >= Fogueiras.SOMA_MIN && lenha <= Fogueiras.SOMA_MAX, "a tora somou fora de 2 a 4 min: " + lenha);
			a.assertTrue(toras.getCount() == 2, "a tora não foi gasta: " + toras.getCount());
			a.assertTrue(level.getBlockState(f).is(Blocks.CAMPFIRE), "a tora virou bloco em vez de lenha");
			// acesa de novo, queima a lenha guardada
			level.setBlock(f, level.getBlockState(f).setValue(CampfireBlock.LIT, true), 3);
		});
		a.runAfterDelay(40, () -> {
			a.assertTrue(CampfireBlock.isLitCampfire(level.getBlockState(f)), "acesa com lenha, apagou");
			// o teto: perto dele, a tora enche até o teto; cheia, recusa sem gastar
			int teto = Fogueiras.teto(f);
			a.assertTrue(teto >= Fogueiras.TETO_MIN && teto <= Fogueiras.TETO_MAX, "o teto fora de 12 a 15 min: " + teto);
			Fogueiras.definirLenha(level, f, teto - 10);
			ItemStack carvao = new ItemStack(Items.CHARCOAL, 3);
			j.setItemInHand(InteractionHand.MAIN_HAND, carvao);
			usar(j, level, f, carvao);
			a.assertTrue(Fogueiras.lenha(level, f) == teto, "o carvão passou do teto: " + Fogueiras.lenha(level, f) + " de " + teto);
			usar(j, level, f, carvao);
			a.assertTrue(carvao.getCount() == 2, "cheia, gastou o carvão: " + carvao.getCount());
			a.assertTrue(((LenhaDaFogueira) level.getBlockEntity(f)).devilsden$lenha() <= teto, "passou do teto");
			medida(String.format(Locale.ROOT, "a fogueira: o teto em %d tiques (%.1f min)", teto, teto / 1200.0));
			tirar(a, j);
			a.succeed();
		});
	}

	private static void usar(ServerPlayer j, ServerLevel level, BlockPos onde, ItemStack item) {
		j.gameMode.useItemOn(j, level, item, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(onde), Direction.UP, onde, false));
	}

	// ---------------------------------------------------------------- D. o roer

	/** O cômodo de pedregulho posto, na N2: o 1º bloco sai de 15 a 30 s depois da 1ª rachadura. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_brecha", timeoutTicks = 1000)
	public void aBrechaNoComodoDePedregulho(GameTestHelper a) {
		arena(a);
		comodo(a, 4, 4, PEDREGULHO, true);
		ServerPlayer j = jogador(a, 4.5, 0, 4.5);
		CriaturaDoVirus c = criatura(a, 4, 0, 9, 0x4A02L, 2);
		aoFim(a, 1000, c, j);
		cacar(c, j);
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		int[] estalos = estalosDoRoer(a, c, e);
		a.succeedWhen(() -> {
			a.assertTrue(e.roidos >= 1, "nenhum bloco roído ainda (rachaduras: " + e.rachadasOnde.size() + ")");
			int t = e.temposDeRoer.get(0);
			BlockPos onde = e.roidosOnde.get(0);
			medida(String.format(Locale.ROOT, "a brecha no pedregulho: o 1º bloco em %d tiques (%.1f s), em %s; %d ROER no 1º bloco", t, t / 20.0,
					onde.toShortString(), estalos[0]));
			a.assertTrue(t >= 300 && t <= 600, "o pedregulho saiu fora de 15 a 30 s: " + t + " tiques");
			a.assertTrue(a.getLevel().getBlockState(onde).isAir(), "o lugar roído não ficou vazio");
			// o evento ROER (106) aos clientes A CADA ESTALO do roer (no 1º e a cada 20 tiques: o contrato do EventosDaCriatura; a V3 repete a ação a
			// cada evento): contados os tiques de ROER enquanto o 1º bloco é roído (a 7ª onda, 22/11/2026; antes, "o último ≥ a 1ª rachadura + t -
			// 20", que a célula seguinte, com o 1º estalo dela no mesmo tique, deixava passar com o ROER só no 1º estalo: a rodada do ANTES de 05:11)
			a.assertTrue(estalos[0] >= estalosMinimos(t), "o roer não mandou o ROER (106) a cada estalo: " + estalos[0] + " no 1º bloco, em " + t
					+ " tiques (no mínimo " + estalosMinimos(t) + ": 1 a cada 20)");
			tirar(a, c, j);
		});
	}

	/**
	 * Os tiques em que o ROER (106) saiu enquanto o 1º bloco era roído ({@code estado.roidos} ainda 0), contados a cada tique do teste pelo
	 * gancho {@code emitidoEm} (a 7ª onda, 22/11/2026, o item 6: o compasso do estalo, no 1º e a cada 20 tiques; com o ROER só no 1º estalo,
	 * um por recomeço do bloco).
	 */
	static int[] estalosDoRoer(GameTestHelper a, CriaturaDoVirus c, EstadoDoAbrigo e) {
		int[] estalos = {0};
		long[] ultimo = {-1};
		a.onEachTick(() -> {
			long r = c.emitidoEm(EventosDaCriatura.ROER);
			if (e.roidos == 0 && r >= 0 && r != ultimo[0]) {
				ultimo[0] = r;
				estalos[0]++;
			}
		});
		return estalos;
	}

	/** O mínimo de ROER num bloco de {@code t} tiques: 1 a cada 20, com a folga de um (uma pausa no meio), e nunca menos de 3. */
	static int estalosMinimos(int t) {
		return Math.max(3, t / 20 - 1);
	}

	/** O mesmo cômodo GERADO (sem marca) e uma janela gerada: em 20 s, nada sai. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_gerado", timeoutTicks = 500)
	public void oBlocoGeradoNunca(GameTestHelper a) {
		arena(a);
		comodo(a, 4, 4, PEDREGULHO, false);
		por(a, 4, 1, 2, Blocks.GLASS.defaultBlockState(), false);
		ServerPlayer j = jogador(a, 4.5, 0, 4.5);
		CriaturaDoVirus c = criatura(a, 4, 0, 9, 0x4A03L, 2);
		aoFim(a, 500, c, j);
		cacar(c, j);
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		a.runAfterDelay(400, () -> {
			for (int dx = -2; dx <= 2; dx++) {
				for (int dz = -2; dz <= 2; dz++) {
					for (int dy = 0; dy <= 3; dy++) {
						boolean borda = Math.abs(dx) == 2 || Math.abs(dz) == 2 || dy == 3;
						BlockPos p = a.absolutePos(new BlockPos(4 + dx, dy, 4 + dz));
						if (borda) {
							a.assertFalse(a.getLevel().getBlockState(p).isAir(), "um bloco gerado saiu em " + p.toShortString());
						}
					}
				}
			}
			a.assertTrue(e.roidos == 0 && e.vidros == 0 && e.rachadasOnde.isEmpty(), "ela rachou o gerado: " + e.rachadasOnde);
			medida("o gerado em 20 s: nada roído; cavadas " + e.cavadas);
			tirar(a, c, j);
			a.succeed();
		});
	}

	/**
	 * A tocha na brecha a faz trocar de parede; a tocha de dentro, longe da brecha, não para o roer. O cômodo de terra posta (4 a 8 s por
	 * bloco), N2: na 1ª rachadura, uma tocha presa no bloco rachado, por dentro; ela larga e racha outro lugar, longe dali.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_tocha", timeoutTicks = 900)
	public void aTochaNaBrechaATrocaDeParede(GameTestHelper a) {
		arena(a);
		comodo(a, 4, 4, TERRA, true);
		a.setBlock(new BlockPos(4, 0, 4), Blocks.TORCH);
		ServerPlayer j = jogador(a, 4.5, 0, 3.5);
		CriaturaDoVirus c = criatura(a, 4, 0, 9, 0x4A04L, 2);
		aoFim(a, 900, c, j);
		cacar(c, j);
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		BlockPos[] rachada = new BlockPos[1];
		a.onEachTick(() -> {
			if (rachada[0] == null && !e.rachadasOnde.isEmpty()) {
				rachada[0] = e.rachadasOnde.get(0);
				tochaPorDentro(a, rachada[0], 4, 4);
			}
		});
		a.succeedWhen(() -> {
			a.assertTrue(rachada[0] != null, "nenhuma rachadura ainda");
			a.assertTrue(e.trocas >= 1, "a tocha na brecha não a fez trocar de parede");
			a.assertFalse(a.getLevel().getBlockState(rachada[0]).isAir(), "ela roeu o bloco com a tocha");
			BlockPos outra = e.rachadasOnde.stream().filter(p -> p.distManhattan(rachada[0]) > 2 && Math.max(Math.abs(p.getX() - rachada[0].getX()),
					Math.abs(p.getZ() - rachada[0].getZ())) > 2).findFirst().orElse(null);
			a.assertTrue(outra != null, "ela não rachou outro lugar longe da tocha: " + e.rachadasOnde);
			a.assertTrue(a.getLevel().getBlockState(a.absolutePos(new BlockPos(4, 0, 4))).is(Blocks.TORCH), "a tocha de dentro saiu");
			medida("a tocha na brecha: rachou " + rachada[0].toShortString() + ", trocou para " + outra.toShortString());
			tirar(a, c, j);
		});
	}

	// ---------------------------------------------------------------- a silenciosa: a porta que ela abre e o bloco que ela rói

	/**
	 * Um jogador de teste em sobrevivência (o molde do {@code GameTestsV0.jogadorEmSobrevivencia}) que GUARDA os pacotes de som, de evento e de
	 * partícula que o servidor lhe manda: o que ele "ouviria". As mãos vazias (o kit da V5 no cliente), olhando para o sul.
	 */
	static ServerPlayer ouvinte(GameTestHelper a, double x, double y, double z, List<Packet<?>> recebidos) {
		ServerLevel level = a.getLevel();
		ServerPlayer j = new ServerPlayer(level.getServer(), level, new GameProfile(UUID.randomUUID(), "teste-ouvinte")) {
			@Override
			public boolean isSpectator() {
				return false;
			}

			@Override
			public boolean isCreative() {
				return false;
			}
		};
		Connection conexao = new Connection(PacketFlow.SERVERBOUND) {
			@Override
			public void send(Packet<?> pacote, @Nullable PacketSendListener ouvinte) {
				if (pacote instanceof ClientboundSoundPacket || pacote instanceof ClientboundLevelEventPacket
						|| pacote instanceof ClientboundLevelParticlesPacket) {
					recebidos.add(pacote);
				}
			}
		};
		level.getServer().getPlayerList().placeNewPlayer(conexao, j);
		j.setGameMode(GameType.SURVIVAL);
		j.getInventory().clearContent();
		BlockPos o = a.absolutePos(BlockPos.ZERO);
		j.moveTo(o.getX() + x, o.getY() + y, o.getZ() + z, 0.0F, 0.0F);
		j.setYHeadRot(0.0F);
		// a rede da higiene (22/11/2026): o ouvinte sai do mundo quando o teste dele acaba, por qualquer caminho
		return GameTestsV0.soDoTeste(a, j);
	}

	/**
	 * A largura do corpo SEM o teto da caixa (0,9 × a escala): a conta das sementes dos testes. Com o teto 0,89 (22/11/2026) toda largura fica
	 * abaixo dos 0,98 de antes, e a conta pela largura da caixa mudaria a semente de quatro testes (o da saída de emergência e três da
	 * GameTestsV4); pela escala, cada teste segue com a criatura dele (só a caixa da grande fica mais estreita).
	 */
	static float larguraSemTeto(Genoma g) {
		return Genoma.LARGURA * g.escala();
	}

	/** A 1ª semente de {@code base} em diante da SILENCIOSA (o jeito da caça), de 1 coluna e sem o gene de escalar. */
	static long sementeSilenciosa(long base, double larguraMax) {
		for (long s = base; ; s++) {
			Genoma g = Genomas.sortear(s);
			if (larguraSemTeto(g) < larguraMax && !g.escalador() && NumerosDaCaca.de(g).jeito() == JeitoDaCaca.SILENCIOSA) {
				return s;
			}
		}
	}

	/** Ele recebeu o som (o pacote de som do jogo) em até 1,5 bloco do lugar? */
	static boolean ouviuOSom(List<Packet<?>> recebidos, net.minecraft.sounds.SoundEvent som, BlockPos onde) {
		synchronized (recebidos) {
			for (Packet<?> p : recebidos) {
				if (p instanceof ClientboundSoundPacket sp && sp.getSound().value() == som
						&& Vec3.atCenterOf(onde).distanceToSqr(sp.getX(), sp.getY(), sp.getZ()) <= 2.25) {
					return true;
				}
			}
		}
		return false;
	}

	/** Ele recebeu o som em até 1,5 bloco do lugar, no tom de {@code tomMin} a {@code tomMax} e na categoria dada? */
	static boolean ouviuNoTom(List<Packet<?>> recebidos, net.minecraft.sounds.SoundEvent som, BlockPos onde, float tomMin, float tomMax,
			SoundSource categoria) {
		synchronized (recebidos) {
			for (Packet<?> p : recebidos) {
				if (p instanceof ClientboundSoundPacket sp && sp.getSound().value() == som && sp.getSource() == categoria
						&& sp.getPitch() >= tomMin && sp.getPitch() <= tomMax
						&& Vec3.atCenterOf(onde).distanceToSqr(sp.getX(), sp.getY(), sp.getZ()) <= 2.25) {
					return true;
				}
			}
		}
		return false;
	}

	/** Ele recebeu o evento de nível do tipo dado no lugar? */
	static boolean recebeuOEvento(List<Packet<?>> recebidos, int tipo, BlockPos onde) {
		synchronized (recebidos) {
			for (Packet<?> p : recebidos) {
				if (p instanceof ClientboundLevelEventPacket ev && ev.getType() == tipo && ev.getPos().equals(onde)) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * A PORTA QUE A SILENCIOSA ABRE SÓ SE OUVE DE PERTO (o pedido do integrador, 21/11/2026, achado pela V6: a regra da silenciosa é "só a menos
	 * de 8 blocos"): a porta de madeira posta no cômodo de pedra, na N2, aberta pela silenciosa. O jogador de dentro (a ~2 blocos) ouve a porta
	 * abrir; o outro, numa caixa a ~12 blocos, não (antes, o {@code setOpen} do jogo tocava a 16 blocos). A porta abre igual.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_silenciosa_porta", timeoutTicks = 600)
	public void aPortaQueASilenciosaAbreSoSeOuveDePerto(GameTestHelper a) {
		arena(a);
		comodo(a, 4, 4, PEDRA, false);
		porta(a, 4, 6, true);
		caixa(a, 4, 18, 2, PEDRA, false);
		List<Packet<?>> perto = Collections.synchronizedList(new ArrayList<>());
		List<Packet<?>> longe = Collections.synchronizedList(new ArrayList<>());
		ServerPlayer j = ouvinte(a, 4.5, 0, 4.5, perto);
		ServerPlayer outro = ouvinte(a, 4.5, 0, 18.5, longe);
		CriaturaDoVirus c = criatura(a, 4, 0, 10, sementeSilenciosa(0x4A17L, 0.98), 2);
		aoFim(a, 600, c, j, outro);
		a.assertTrue(c.silenciosa(), "a criatura do teste não é a silenciosa");
		cacar(c, j);
		BlockPos p = a.absolutePos(new BlockPos(4, 0, 6));
		a.succeedWhen(() -> {
			BlockState s = a.getLevel().getBlockState(p);
			a.assertTrue(s.is(Blocks.OAK_DOOR) && s.getValue(DoorBlock.OPEN), "a porta ainda não abriu (a fase " + c.fase() + "; " + MetasDoAbrigo.estado(c).motivo() + ")");
			double d = Math.sqrt(outro.distanceToSqr(Vec3.atCenterOf(p)));
			a.assertTrue(d >= 8.0 && d <= 16.0, "o jogador de longe fora de 8 a 16 blocos da porta: " + d);
			// a porta (o som do setOpen: o tom de 0,9 a 1,0, nos BLOCOS) e o rangido dela (o tom 0,5, nos hostis) são o mesmo som: separados
			// pelo tom (a 3ª onda, o D13: antes, o rangido sozinho passava no lugar da porta) e pela categoria (o D14)
			a.assertTrue(ouviuNoTom(perto, SoundEvents.WOODEN_DOOR_OPEN, p, 0.85F, 1.05F, SoundSource.BLOCKS),
					"o jogador de perto não ouviu a porta abrir (o tom de 0,9 a 1,0, na categoria dos blocos)");
			a.assertTrue(ouviuNoTom(perto, SoundEvents.WOODEN_DOOR_OPEN, p, 0.45F, 0.55F, SoundSource.HOSTILE),
					"o jogador de perto não ouviu o rangido dela (o tom 0,5)");
			a.assertFalse(ouviuOSom(longe, SoundEvents.WOODEN_DOOR_OPEN, p), String.format(Locale.ROOT,
					"a %.1f blocos, ele ouviu a porta que a silenciosa abriu", d));
			medida(String.format(Locale.ROOT, "a porta da silenciosa: abriu; ouvida a ~2 blocos, não a %.1f", d));
			tirar(a, c, j, outro);
		});
	}

	/**
	 * O BLOCO QUE A SILENCIOSA RÓI SÓ SE OUVE DE PERTO (o mesmo pedido): o cômodo de terra posta, na N2, roído pela silenciosa. O jogador de
	 * dentro recebe o evento do bloco que quebra (o 2001: as partículas e o som); o outro, a ~12 blocos, não recebe o evento (antes ia a 64
	 * blocos e soava a 16), mas vê as partículas do bloco: o bloco quebra igual, só o som muda.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_silenciosa_bloco", timeoutTicks = 600)
	public void oBlocoQueASilenciosaRoiSoSeOuveDePerto(GameTestHelper a) {
		arena(a);
		comodo(a, 4, 4, TERRA, true);
		caixa(a, 4, 18, 2, PEDRA, false);
		List<Packet<?>> perto = Collections.synchronizedList(new ArrayList<>());
		List<Packet<?>> longe = Collections.synchronizedList(new ArrayList<>());
		ServerPlayer j = ouvinte(a, 4.5, 0, 4.5, perto);
		ServerPlayer outro = ouvinte(a, 4.5, 0, 18.5, longe);
		CriaturaDoVirus c = criatura(a, 4, 0, 10, sementeSilenciosa(0x4A18L, 0.98), 2);
		aoFim(a, 600, c, j, outro);
		a.assertTrue(c.silenciosa(), "a criatura do teste não é a silenciosa");
		cacar(c, j);
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		a.succeedWhen(() -> {
			a.assertTrue(e.roidos >= 1, "nenhum bloco roído ainda (a fase " + c.fase() + "; " + e.motivo() + ")");
			BlockPos onde = e.roidosOnde.get(0);
			double d = Math.sqrt(outro.distanceToSqr(Vec3.atCenterOf(onde)));
			a.assertTrue(d >= 8.0, "o jogador de longe a menos de 8 blocos do bloco roído: " + d);
			a.assertTrue(recebeuOEvento(perto, LevelEvent.PARTICLES_DESTROY_BLOCK, onde), "o jogador de perto não ouviu o bloco quebrar");
			a.assertFalse(recebeuOEvento(longe, LevelEvent.PARTICLES_DESTROY_BLOCK, onde), String.format(Locale.ROOT,
					"a %.1f blocos, ele ouviu o bloco que a silenciosa roeu", d));
			boolean particulas;
			synchronized (longe) {
				particulas = longe.stream().anyMatch(x -> x instanceof ClientboundLevelParticlesPacket);
			}
			a.assertTrue(particulas, "o jogador de longe não viu as partículas do bloco que quebrou");
			medida(String.format(Locale.ROOT, "o bloco roído pela silenciosa: o evento só de perto; a %.1f blocos, as partículas sem o som", d));
			tirar(a, c, j, outro);
		});
	}

	// ---------------------------------------------------------------- a silenciosa: a 3ª onda (a 2ª reverificação, 21/11/2026; a V6)

	/** A 1ª semente de {@code base} em diante que NÃO é a silenciosa (a comum, que soa), sem o gene de escalar. */
	static long sementeQueSoa(long base) {
		for (long s = base; ; s++) {
			Genoma g = Genomas.sortear(s);
			if (!g.escalador() && NumerosDaCaca.de(g).jeito() != JeitoDaCaca.SILENCIOSA) {
				return s;
			}
		}
	}

	/** Quantos sons chegaram no lugar: o som com posição a até 1,5 bloco do meio dele e o evento de nível nele. */
	static int sonsNoLugar(List<Packet<?>> recebidos, BlockPos onde) {
		Vec3 m = Vec3.atCenterOf(onde);
		int n = 0;
		synchronized (recebidos) {
			for (Packet<?> p : recebidos) {
				if (p instanceof ClientboundSoundPacket sp && m.distanceToSqr(sp.getX(), sp.getY(), sp.getZ()) <= 2.25) {
					n++;
				} else if (p instanceof ClientboundLevelEventPacket ev && ev.getPos().equals(onde)) {
					n++;
				}
			}
		}
		return n;
	}

	/** Uma porta de FERRO (as duas metades) no lugar relativo (x, 0, z), voltada para o sul. */
	static void portaDeFerro(GameTestHelper a, int x, int z, boolean posto) {
		BlockState baixo = Blocks.IRON_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.SOUTH).setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER);
		por(a, x, 0, z, baixo, posto);
		por(a, x, 1, z, baixo.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), posto);
	}

	/**
	 * A SILENCIOSA NA BORDA DA BRECHA DE CIMA (o D5 da 2ª reverificação, 21/11/2026): a casa de piso elevado, a brecha de 2 células com o nó
	 * um degrau acima de onde ela fica; ela rói a célula de cima com os pés a ~3,2 blocos do meio dela, chegando de lado (o
	 * {@code RoerOAbrigo.perto()} deixa até 0,9 bloco de folga em x e em z). Sozinha, o roer e o arranhar dessa célula vão só a quem está a
	 * menos de 8 blocos: o jogador a 5 ouve, o de 12 não ouve nada. (Na junção 18, a esfera de 3 blocos do {@code TocadorDoAbrigo} a deixava de
	 * fora, e o roer dela ia a 16 blocos.)
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_silenciosa_borda", timeoutTicks = 100)
	public void aSilenciosaNaBordaDaBrechaDeCimaSeCala(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		// a célula de cima da brecha: o chão dela em y 0, o nó (a célula de baixo) no degrau, em y 1, e a de cima em y 2
		BlockPos cel = a.absolutePos(new BlockPos(4, 2, 4));
		BlockState parede = Blocks.STONE_BRICKS.defaultBlockState();
		List<Packet<?>> perto = Collections.synchronizedList(new ArrayList<>());
		List<Packet<?>> longe = Collections.synchronizedList(new ArrayList<>());
		List<Entity> tirar = new ArrayList<>();
		try {
			tirar.add(ouvinte(a, 9.5, 2.0, 4.5, perto));
			tirar.add(ouvinte(a, 16.5, 2.0, 4.5, longe));
			CriaturaDoVirus c = criatura(a, 2, 0, 4, sementeSilenciosa(0x4A19L, 1.5), 3);
			tirar.add(c);
			// os pés na borda: 1,9 bloco de lado e 0,4 de frente do meio da célula, 2,5 abaixo dele
			Vec3 m = Vec3.atCenterOf(cel);
			c.moveTo(m.x - 1.9, m.y - 2.5, m.z - 0.4, 0.0F, 0.0F);
			a.assertTrue(c.silenciosa(), "a criatura do teste não é a silenciosa");
			double d = Math.sqrt(c.distanceToSqr(m));
			a.assertTrue(d > 3.04 && d < 3.27, String.format(Locale.ROOT, "os pés fora da borda do D5 (3,04 a 3,27): %.2f", d));
			String[] nomes = {"o roer", "o arranhar"};
			for (int i = 0; i < nomes.length; i++) {
				perto.clear();
				longe.clear();
				if (i == 0) {
					SonsDoAbrigo.tocador().roer(level, cel, parede, c);
				} else {
					SonsDoAbrigo.tocador().arranhar(level, cel, parede, c);
				}
				int p = sonsNoLugar(perto, cel);
				int l = sonsNoLugar(longe, cel);
				a.assertTrue(p > 0, nomes[i] + " da silenciosa na borda não chegou ao jogador a 5 blocos");
				a.assertTrue(l == 0, String.format(Locale.ROOT, "%s da silenciosa sozinha, com os pés a %.2f blocos da célula de cima, chegou %d vez(es) ao"
						+ " jogador a 12 blocos", nomes[i], d, l));
			}
			medida(String.format(Locale.ROOT, "a silenciosa na borda da brecha de cima (%.2f blocos): o roer e o arranhar só de perto", d));
			a.succeed();
		} finally {
			tirar(a, tirar.toArray(new Entity[0]));
		}
	}

	/**
	 * A TERRA DA SILENCIOSA COM A COMUM SE ENTERRANDO (o D6 da 2ª reverificação, 21/11/2026): uma comum começa o enterrar e voltar (a fase
	 * ENTERRANDO) a 16 blocos do destino, e a silenciosa começa o dela para o MESMO destino. A terra da comum chega aos dois jogadores (a 5 e a
	 * 12 blocos do destino); a da silenciosa, só ao de 5. (Na junção 18, a regra de todas a até 64 blocos do destino deixava a terra dela ir a
	 * 16 blocos com a comum em ENTERRANDO perto.) O caminho é o do jogo: o {@code PonteDaEntidade.enterrarEVoltar}.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_silenciosa_terra", timeoutTicks = 100)
	public void aTerraDaSilenciosaSeCalaComAComumEnterrando(GameTestHelper a) {
		BlockPos destino = a.absolutePos(new BlockPos(4, 0, 4));
		List<Packet<?>> perto = Collections.synchronizedList(new ArrayList<>());
		List<Packet<?>> longe = Collections.synchronizedList(new ArrayList<>());
		List<Entity> tirar = new ArrayList<>();
		try {
			tirar.add(ouvinte(a, 9.5, 0.0, 4.5, perto));
			tirar.add(ouvinte(a, 16.5, 0.0, 4.5, longe));
			CriaturaDoVirus comum = criatura(a, 4, 0, 20, sementeQueSoa(0x4A1AL), 3);
			tirar.add(comum);
			CriaturaDoVirus silenciosa = criatura(a, 4, 0, 24, sementeSilenciosa(0x4A1BL, 1.5), 3);
			tirar.add(silenciosa);
			a.assertFalse(comum.silenciosa(), "a comum do teste é a silenciosa");
			a.assertTrue(silenciosa.silenciosa(), "a silenciosa do teste não é a silenciosa");
			// a comum se enterra para o destino: a terra dela chega aos dois
			perto.clear();
			longe.clear();
			a.assertTrue(PonteDaEntidade.enterrarEVoltar(comum, 200, destino), "a comum não começou a se enterrar (a fase " + comum.fase() + ")");
			int pc = sonsNoLugar(perto, destino);
			int lc = sonsNoLugar(longe, destino);
			a.assertTrue(pc > 0 && lc == pc, "a terra da comum: " + pc + " ao jogador a 5 blocos e " + lc + " ao de 12");
			a.assertTrue(comum.fase() == Fase.ENTERRANDO, "a comum não está em ENTERRANDO: " + comum.fase());
			// a silenciosa começa o dela, para o mesmo destino, com a comum em ENTERRANDO a 16 blocos dele
			perto.clear();
			longe.clear();
			a.assertTrue(PonteDaEntidade.enterrarEVoltar(silenciosa, 200, destino), "a silenciosa não começou a se enterrar (a fase " + silenciosa.fase()
					+ ")");
			int ps = sonsNoLugar(perto, destino);
			int ls = sonsNoLugar(longe, destino);
			a.assertTrue(ps == pc, "a terra da silenciosa chegou " + ps + " vez(es) ao jogador a 5 blocos, e a da comum " + pc);
			a.assertTrue(ls == 0, "a terra da silenciosa chegou " + ls + " vez(es) ao jogador a 12 blocos, com a comum em ENTERRANDO a 16 blocos do"
					+ " destino");
			medida("a terra da silenciosa com a comum se enterrando: só de perto");
			a.succeed();
		} finally {
			tirar(a, tirar.toArray(new Entity[0]));
		}
	}

	/**
	 * A PORTA DE FERRO QUE A SILENCIOSA RÓI SÓ SE OUVE DE PERTO (o FALTA do acréscimo da porta, a 2ª reverificação, 21/11/2026): a porta de
	 * ferro posta no cômodo de pedra gerada (só ela se rói), na N3 pesada. Ela rói uma metade pela dureza; a outra quebra por tabela (o
	 * {@code DoorBlock.updateShape} sem o par: o {@code Level.destroyBlock}, o evento 2001 a 64 blocos e o som a 16). O jogador de dentro
	 * recebe o evento das duas metades; o outro, numa caixa a ~12 blocos, de nenhuma.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_silenciosa_ferro", timeoutTicks = 2400)
	public void aPortaDeFerroQueASilenciosaRoiSoSeOuveDePerto(GameTestHelper a) {
		arena(a);
		comodo(a, 4, 4, PEDRA, false);
		portaDeFerro(a, 4, 6, true);
		caixa(a, 4, 18, 2, PEDRA, false);
		List<Packet<?>> perto = Collections.synchronizedList(new ArrayList<>());
		List<Packet<?>> longe = Collections.synchronizedList(new ArrayList<>());
		ServerPlayer j = ouvinte(a, 4.5, 0, 4.5, perto);
		ServerPlayer outro = ouvinte(a, 4.5, 0, 18.5, longe);
		CriaturaDoVirus c = criatura(a, 4, 0, 10, sementeSilenciosa(0x4A1CL, 0.98), 3);
		PonteDaEntidade.definirPesada(c, true);
		aoFim(a, 2400, c, j, outro);
		a.assertTrue(c.silenciosa(), "a criatura do teste não é a silenciosa");
		cacar(c, j);
		BlockPos baixo = a.absolutePos(new BlockPos(4, 0, 6));
		BlockPos cima = baixo.above();
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		a.succeedWhen(() -> {
			ServerLevel level = a.getLevel();
			a.assertTrue(e.roidos >= 1, "nenhum bloco roído ainda (a fase " + c.fase() + "; " + e.motivo() + ")");
			a.assertTrue(level.getBlockState(baixo).isAir() && level.getBlockState(cima).isAir(), "a porta de ferro ainda tem metade de pé: "
					+ level.getBlockState(baixo) + " / " + level.getBlockState(cima));
			double d = Math.sqrt(outro.distanceToSqr(Vec3.atCenterOf(baixo)));
			a.assertTrue(d >= 8.0, "o jogador de longe a menos de 8 blocos da porta: " + d);
			a.assertTrue(recebeuOEvento(perto, LevelEvent.PARTICLES_DESTROY_BLOCK, baixo) && recebeuOEvento(perto, LevelEvent.PARTICLES_DESTROY_BLOCK, cima),
					"o jogador de perto não ouviu as duas metades da porta de ferro quebrarem");
			a.assertFalse(recebeuOEvento(longe, LevelEvent.PARTICLES_DESTROY_BLOCK, baixo), String.format(Locale.ROOT,
					"a %.1f blocos, ele ouviu a metade de baixo da porta de ferro quebrar", d));
			a.assertFalse(recebeuOEvento(longe, LevelEvent.PARTICLES_DESTROY_BLOCK, cima), String.format(Locale.ROOT,
					"a %.1f blocos, ele ouviu a metade de cima da porta de ferro quebrar", d));
			medida(String.format(Locale.ROOT, "a porta de ferro da silenciosa: as duas metades só de perto; a %.1f blocos, nada", d));
			tirar(a, c, j, outro);
		});
	}

	/**
	 * O QUE CAI COM O BLOCO DA SILENCIOSA SÓ SE OUVE DE PERTO (a 3ª onda, o FALTA do acréscimo da porta): no bloco de pedra posto, a escada,
	 * a placa de parede, o botão e a alavanca presos nos 4 lados e a moldura em cima; noutro, o quadro. Tirado cada bloco pela zona da
	 * silenciosa (a {@code QuebraCalada}, o caminho do {@code RoerOAbrigo}), o que perdeu o apoio quebra igual (vira ar; a moldura e o quadro
	 * saem), e o som (o 2001 de cada um, o som da moldura e o do quadro) chega ao jogador a 5 blocos e não ao de 12, que vê as partículas. Da
	 * comum (fora da zona), o jogo de sempre: o 2001 da escada chega aos dois.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_silenciosa_tabela", timeoutTicks = 100)
	public void oQueCaiComOBlocoDaSilenciosaSoSeOuveDePerto(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		List<Packet<?>> perto = Collections.synchronizedList(new ArrayList<>());
		List<Packet<?>> longe = Collections.synchronizedList(new ArrayList<>());
		List<Entity> tirar = new ArrayList<>();
		try {
			tirar.add(ouvinte(a, 4.5, 1.0, 9.5, perto));
			tirar.add(ouvinte(a, 4.5, 1.0, 16.5, longe));
			BlockPos bloco = a.absolutePos(new BlockPos(4, 1, 4));
			por(a, 4, 1, 4, PEDRA, true);
			BlockPos escada = bloco.south();
			BlockPos placa = bloco.north();
			BlockPos botao = bloco.east();
			BlockPos alavanca = bloco.west();
			level.setBlock(escada, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.SOUTH), Block.UPDATE_ALL);
			level.setBlock(placa, Blocks.OAK_WALL_SIGN.defaultBlockState().setValue(WallSignBlock.FACING, Direction.NORTH), Block.UPDATE_ALL);
			level.setBlock(botao, Blocks.STONE_BUTTON.defaultBlockState().setValue(ButtonBlock.FACE, AttachFace.WALL)
					.setValue(ButtonBlock.FACING, Direction.EAST), Block.UPDATE_ALL);
			level.setBlock(alavanca, Blocks.LEVER.defaultBlockState().setValue(LeverBlock.FACE, AttachFace.WALL).setValue(LeverBlock.FACING,
					Direction.WEST), Block.UPDATE_ALL);
			ItemFrame moldura = new ItemFrame(level, bloco.above(), Direction.UP);
			level.addFreshEntity(moldura);
			BlockPos outro = a.absolutePos(new BlockPos(8, 1, 4));
			por(a, 8, 1, 4, PEDRA, true);
			Painting quadro = new Painting(level, outro.south(), Direction.SOUTH, BuiltInRegistries.PAINTING_VARIANT.getHolderOrThrow(
					PaintingVariants.KEBAB));
			level.addFreshEntity(quadro);
			// a planta comum em cima do bloco (a papoula na terra posta): quebra no mesmo tique (o BushBlock.updateShape dá o ar), na zona
			BlockPos terra = a.absolutePos(new BlockPos(6, 1, 7));
			por(a, 6, 1, 7, TERRA, true);
			BlockPos flor = terra.above();
			level.setBlock(flor, Blocks.POPPY.defaultBlockState(), Block.UPDATE_ALL);
			BlockPos[] presos = {escada, placa, botao, alavanca, flor};
			for (BlockPos p : presos) {
				a.assertFalse(level.getBlockState(p).isAir(), "o preso não ficou em " + p.toShortString());
			}
			a.assertTrue(moldura.survives() && quadro.survives(), "a moldura ou o quadro não se seguram");

			perto.clear();
			longe.clear();
			QuebraCalada.tirar(true, level, new AABB(bloco).inflate(3.0), () -> level.removeBlock(bloco, false));
			QuebraCalada.tirar(true, level, new AABB(outro).inflate(3.0), () -> level.removeBlock(outro, false));
			QuebraCalada.tirar(true, level, new AABB(terra).inflate(3.0), () -> level.removeBlock(terra, false));
			for (BlockPos p : presos) {
				a.assertTrue(level.getBlockState(p).isAir(), "o preso não caiu com o bloco: " + level.getBlockState(p));
				a.assertTrue(recebeuOEvento(perto, LevelEvent.PARTICLES_DESTROY_BLOCK, p), "o jogador a 5 blocos não ouviu cair o preso em "
						+ p.toShortString());
				a.assertFalse(recebeuOEvento(longe, LevelEvent.PARTICLES_DESTROY_BLOCK, p), "o jogador a 12 blocos ouviu cair o preso em "
						+ p.toShortString() + " (o bloco da silenciosa)");
			}
			a.assertTrue(moldura.isRemoved() && quadro.isRemoved(), "a moldura ou o quadro não caiu com o bloco");
			a.assertTrue(ouviuOSom(perto, moldura.getBreakSound(), bloco.above()), "o jogador a 5 blocos não ouviu a moldura cair");
			a.assertTrue(ouviuOSom(perto, SoundEvents.PAINTING_BREAK, outro.south()), "o jogador a 5 blocos não ouviu o quadro cair");
			a.assertFalse(ouviuOSom(longe, moldura.getBreakSound(), bloco.above()), "o jogador a 12 blocos ouviu a moldura cair");
			a.assertFalse(ouviuOSom(longe, SoundEvents.PAINTING_BREAK, outro.south()), "o jogador a 12 blocos ouviu o quadro cair");
			boolean particulas;
			synchronized (longe) {
				particulas = longe.stream().anyMatch(x -> x instanceof ClientboundLevelParticlesPacket);
			}
			a.assertTrue(particulas, "o jogador a 12 blocos não viu as partículas do que caiu");

			// a comum (fora da zona): o jogo de sempre
			por(a, 4, 1, 4, PEDRA, true);
			level.setBlock(escada, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.SOUTH), Block.UPDATE_ALL);
			perto.clear();
			longe.clear();
			QuebraCalada.tirar(false, level, new AABB(bloco).inflate(3.0), () -> level.removeBlock(bloco, false));
			a.assertTrue(level.getBlockState(escada).isAir(), "a escada da comum não caiu");
			a.assertTrue(recebeuOEvento(longe, LevelEvent.PARTICLES_DESTROY_BLOCK, escada), "da comum, o 2001 da escada não chegou a 12 blocos");
			medida("o que cai com o bloco da silenciosa (a escada, a placa, o botão, a alavanca, a moldura e o quadro): só de perto");
			a.succeed();
		} finally {
			for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, new AABB(a.absolutePos(new BlockPos(0, -2, 0))).minmax(
					new AABB(a.absolutePos(new BlockPos(12, 6, 10)))))) {
				item.discard();
			}
			tirar(a, tirar.toArray(new Entity[0]));
		}
	}

	/**
	 * O PENDURADO DA SILENCIOSA SOA COMO NO JOGO (a 4ª onda da revisão independente, 21/11/2026): o quadro que cai com o
	 * {@code doEntityDrops} desligado não soa nem solta o item ({@code Painting.dropItem}: tudo dentro do if da regra), e a moldura já calada
	 * (o {@code Silent}) cai muda ({@code Entity.playSound}); a moldura comum soa, só a menos de 8 blocos. Num lote próprio: a regra do jogo
	 * muda e volta no fim.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_silenciosa_pendurado_mudo", timeoutTicks = 100)
	public void oPenduradoDaSilenciosaSoaComoNoJogo(GameTestHelper a) {
		ServerLevel level = a.getLevel();
		GameRules.BooleanValue regra = level.getGameRules().getRule(GameRules.RULE_DOENTITYDROPS);
		boolean regraAntes = regra.get();
		List<Packet<?>> perto = Collections.synchronizedList(new ArrayList<>());
		List<Packet<?>> longe = Collections.synchronizedList(new ArrayList<>());
		List<Entity> tirar = new ArrayList<>();
		try {
			tirar.add(ouvinte(a, 8.5, 1.0, 9.5, perto));
			tirar.add(ouvinte(a, 8.5, 1.0, 16.5, longe));
			BlockPos doQuadro = a.absolutePos(new BlockPos(4, 1, 4));
			por(a, 4, 1, 4, PEDRA, true);
			Painting quadro = new Painting(level, doQuadro.south(), Direction.SOUTH, BuiltInRegistries.PAINTING_VARIANT.getHolderOrThrow(
					PaintingVariants.KEBAB));
			level.addFreshEntity(quadro);
			BlockPos daCalada = a.absolutePos(new BlockPos(8, 1, 4));
			por(a, 8, 1, 4, PEDRA, true);
			ItemFrame calada = new ItemFrame(level, daCalada.south(), Direction.SOUTH);
			calada.setSilent(true);
			level.addFreshEntity(calada);
			BlockPos daComum = a.absolutePos(new BlockPos(12, 1, 4));
			por(a, 12, 1, 4, PEDRA, true);
			ItemFrame comum = new ItemFrame(level, daComum.south(), Direction.SOUTH);
			level.addFreshEntity(comum);
			a.assertTrue(quadro.survives() && calada.survives() && comum.survives(), "um pendurado não se segura");

			perto.clear();
			longe.clear();
			regra.set(false, level.getServer());
			QuebraCalada.tirar(true, level, new AABB(doQuadro).inflate(3.0), () -> level.removeBlock(doQuadro, false));
			regra.set(regraAntes, level.getServer());
			QuebraCalada.tirar(true, level, new AABB(daCalada).inflate(3.0), () -> level.removeBlock(daCalada, false));
			QuebraCalada.tirar(true, level, new AABB(daComum).inflate(3.0), () -> level.removeBlock(daComum, false));
			a.assertTrue(quadro.isRemoved() && calada.isRemoved() && comum.isRemoved(), "um pendurado não caiu com o bloco");
			List<String> errado = new ArrayList<>();
			if (ouviuOSom(perto, SoundEvents.PAINTING_BREAK, doQuadro.south())) {
				errado.add("o quadro soou com o doEntityDrops desligado (no jogo, ele cai mudo)");
			}
			if (ouviuOSom(perto, SoundEvents.ITEM_FRAME_BREAK, daCalada.south())) {
				errado.add("a moldura já calada (o Silent) soou (no jogo, ela cai muda)");
			}
			if (!ouviuOSom(perto, SoundEvents.ITEM_FRAME_BREAK, daComum.south())) {
				errado.add("a moldura comum não soou ao jogador a 5 blocos");
			}
			if (ouviuOSom(longe, SoundEvents.ITEM_FRAME_BREAK, daComum.south())) {
				errado.add("a moldura comum soou ao jogador a 12 blocos");
			}
			AABB area = new AABB(a.absolutePos(new BlockPos(0, -2, 0))).minmax(new AABB(a.absolutePos(new BlockPos(16, 6, 10))));
			long quadros = level.getEntitiesOfClass(ItemEntity.class, area, i -> i.getItem().is(Items.PAINTING)).size();
			if (quadros != 0) {
				errado.add("com o doEntityDrops desligado, o quadro soltou o item (" + quadros + ")");
			}
			a.assertTrue(errado.isEmpty(), String.join("; ", errado));
			medida("o pendurado da silenciosa: o quadro sem a regra e a moldura calada caem mudos; a comum soa só de perto");
			a.succeed();
		} finally {
			regra.set(regraAntes, level.getServer());
			for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, new AABB(a.absolutePos(new BlockPos(0, -2, 0))).minmax(
					new AABB(a.absolutePos(new BlockPos(16, 6, 10)))))) {
				item.discard();
			}
			tirar(a, tirar.toArray(new Entity[0]));
		}
	}

	/**
	 * OS PENDURADOS NA BASE DO PILAR FICAM, COM A SILENCIOSA (a 4ª onda da revisão independente, 21/11/2026, a regressão do pilar: a zona da
	 * base tirada procurava os pendurados com a base ainda vazia, antes de a coluna descer): o pilar de terra posta (4 de altura) com o jogador
	 * em cima, a silenciosa na N3. A base que ela rói é a célula da coluna que o plano escolhe (na altura do corpo dela: a de baixo ou a 2ª;
	 * na rodada de 21/11/2026 às 19:06, a 2ª), então há pendurado em todo bloco da coluna menos o topo: uma moldura com um graveto na face
	 * leste dos 3 de baixo e um quadro 1 × 1 na face oeste dos 2 de baixo; no topo, uma moldura com uma pederneira na face norte. Roída a
	 * base, a coluna afunda um bloco: todo pendurado de baixo fica, preso no bloco que está lá (o que desceu, na base), como com a comum e no
	 * jogo (o pendurado só confere o apoio no tique dele, e a base já está cheia); a do topo perde o apoio e cai uma vez, com o item, e o som
	 * dela chega ao jogador do topo e não ao de longe.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_pilar_pendurados", timeoutTicks = 600)
	public void osPenduradosNaBaseDoPilarFicamComASilenciosa(GameTestHelper a) {
		arena(a);
		for (int y = 0; y <= 3; y++) {
			por(a, 4, y, 4, TERRA, true);
		}
		caixa(a, 4, 18, 2, PEDRA, false);
		ServerLevel level = a.getLevel();
		BlockPos topo = a.absolutePos(new BlockPos(4, 3, 4));
		// os pendurados de baixo: a moldura com o graveto na face leste dos blocos 0, 1 e 2; o quadro na face oeste dos blocos 0 e 1
		List<HangingEntity> deBaixo = new ArrayList<>();
		for (int y = 0; y <= 2; y++) {
			BlockPos bloco = a.absolutePos(new BlockPos(4, y, 4));
			ItemFrame moldura = new ItemFrame(level, bloco.east(), Direction.EAST);
			moldura.setItem(new ItemStack(Items.STICK));
			level.addFreshEntity(moldura);
			deBaixo.add(moldura);
			if (y <= 1) {
				Painting quadro = new Painting(level, bloco.west(), Direction.WEST, BuiltInRegistries.PAINTING_VARIANT.getHolderOrThrow(
						PaintingVariants.KEBAB));
				level.addFreshEntity(quadro);
				deBaixo.add(quadro);
			}
		}
		ItemFrame doTopo = new ItemFrame(level, topo.north(), Direction.NORTH);
		doTopo.setItem(new ItemStack(Items.FLINT));
		level.addFreshEntity(doTopo);
		List<Packet<?>> perto = Collections.synchronizedList(new ArrayList<>());
		List<Packet<?>> longe = Collections.synchronizedList(new ArrayList<>());
		ServerPlayer j = ouvinte(a, 4.5, 4, 4.5, perto);
		ServerPlayer outro = ouvinte(a, 4.5, 0, 18.5, longe);
		CriaturaDoVirus c = criatura(a, 4, 0, 9, sementeSilenciosa(0x4A1DL, 1.5), 3);
		aoFim(a, 600, c, j, outro);
		a.assertTrue(c.silenciosa(), "a criatura do teste não é a silenciosa");
		for (HangingEntity h : deBaixo) {
			a.assertTrue(h.isAlive() && h.survives(), "um pendurado não se segura no pilar: " + h.getPos().toShortString());
		}
		a.assertTrue(doTopo.isAlive() && doTopo.survives(), "a moldura do topo não se segura no pilar");
		cacar(c, j);
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		AABB chao = new AABB(a.absolutePos(new BlockPos(-2, -2, -2))).minmax(new AABB(a.absolutePos(new BlockPos(10, 8, 10))));
		a.succeedWhen(() -> {
			a.assertTrue(e.roidos >= 1, "a base ainda não foi roída (a fase " + c.fase() + "; " + e.motivo() + ")");
			a.assertTrue(level.getBlockState(topo).isAir(), "o topo do pilar não desceu");
			int roida = e.roidosOnde.get(0).getY() - a.absolutePos(BlockPos.ZERO).getY();
			for (HangingEntity h : deBaixo) {
				int altura = h.getPos().getY() - a.absolutePos(BlockPos.ZERO).getY();
				a.assertTrue(!h.isRemoved() && h.survives(), String.format(Locale.ROOT, "%s na altura %d caiu (ela roeu a altura %d; com a comum e no jogo,"
						+ " ele fica preso no bloco que está lá)", h instanceof Painting ? "o quadro" : "a moldura", altura, roida));
			}
			a.assertTrue(doTopo.isRemoved(), "a moldura do topo não caiu sem o apoio");
			int molduras = level.getEntitiesOfClass(ItemEntity.class, chao, i -> i.getItem().is(Items.ITEM_FRAME)).size();
			int pederneiras = level.getEntitiesOfClass(ItemEntity.class, chao, i -> i.getItem().is(Items.FLINT)).size();
			int gravetos = level.getEntitiesOfClass(ItemEntity.class, chao, i -> i.getItem().is(Items.STICK)).size();
			int quadros = level.getEntitiesOfClass(ItemEntity.class, chao, i -> i.getItem().is(Items.PAINTING)).size();
			a.assertTrue(molduras == 1 && pederneiras == 1 && gravetos == 0 && quadros == 0, "os itens no chão: " + molduras + " moldura(s), "
					+ pederneiras + " pederneira(s), " + gravetos + " graveto(s), " + quadros + " quadro(s) (só a moldura do topo e o item dela)");
			a.assertTrue(ouviuOSom(perto, SoundEvents.ITEM_FRAME_BREAK, topo.north()), "o jogador do topo não ouviu a moldura do topo cair");
			a.assertFalse(ouviuOSom(longe, SoundEvents.ITEM_FRAME_BREAK, topo.north()), "o jogador de longe ouviu a moldura do topo cair");
			medida("os pendurados no pilar da silenciosa (ela roeu a altura " + roida + "): os de baixo ficaram; a moldura do topo caiu, só de perto");
			for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, chao)) {
				item.discard();
			}
			for (HangingEntity h : deBaixo) {
				h.discard();
			}
			tirar(a, c, j, outro);
		});
	}

	/** A tocha presa no bloco rachado, do lado de dentro do cômodo (o centro em cx, cz). */
	private static void tochaPorDentro(GameTestHelper a, BlockPos rachada, int cx, int cz) {
		BlockPos centro = a.absolutePos(new BlockPos(cx, rachada.getY() - a.absolutePos(BlockPos.ZERO).getY(), cz));
		int dx = Integer.signum(centro.getX() - rachada.getX());
		int dz = Integer.signum(centro.getZ() - rachada.getZ());
		Direction dentro = dx != 0 ? (dx > 0 ? Direction.EAST : Direction.WEST) : (dz > 0 ? Direction.SOUTH : Direction.NORTH);
		BlockPos onde = rachada.relative(dentro);
		BlockState tocha = Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, dentro);
		if (!a.getLevel().getBlockState(onde).isAir()) {
			// o teto rachado: a tocha em pé no chão de dentro, embaixo
			onde = rachada.below();
			tocha = Blocks.TORCH.defaultBlockState();
		}
		a.getLevel().setBlock(onde, tocha, 3);
	}

	/**
	 * A LUZ PARADA NÃO PARA O ROER (a revisão independente, 21/11/2026; o cético pediu este teste): a casa de pedregulho posto (5 × 5) com as 4
	 * tochas do kit da 1ª noite presas no meio de cada face de dentro, à meia altura, na N2. Antes, toda célula da parede ficava a 1 bloco de
	 * uma tocha, e ela trocava de parede a noite inteira (a zona segura eterna, a opção (b) da Q12 que o dono não escolheu). Agora a brecha sai
	 * em até 2 min, sem troca nenhuma, e nenhuma tocha cai no chão (a célula que SEGURA a tocha não se rói: ela abre a coluna ao lado).
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_casa_tochas", timeoutTicks = 2400)
	public void aCasaComAsTochasDoKitSeRoi(GameTestHelper a) {
		arena(a);
		comodo(a, 4, 4, PEDREGULHO, true);
		// as 4 tochas, viradas para dentro (o FACING aponta para fora da parede que as segura)
		BlockPos[] tochas = {new BlockPos(4, 1, 3), new BlockPos(4, 1, 5), new BlockPos(3, 1, 4), new BlockPos(5, 1, 4)};
		Direction[] viradas = {Direction.SOUTH, Direction.NORTH, Direction.EAST, Direction.WEST};
		for (int i = 0; i < tochas.length; i++) {
			a.setBlock(tochas[i], Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, viradas[i]));
		}
		ServerPlayer j = jogador(a, 4.5, 0, 4.5);
		// a criatura de 1 coluna: a brecha reta passa por uma célula do meio da parede (a da tocha, ou a do lado); a larga abriria 2 colunas,
		// uma delas o canto, sem tocha no cubo, e a regra de antes a deixaria roer o canto antes de trocar de parede (o teste não falharia)
		CriaturaDoVirus c = criatura(a, 4, 0, 9, sementeDeTamanho(0x4A13L, 0.98, 0.0), 2);
		aoFim(a, 2400, c, j);
		cacar(c, j);
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		a.onEachTick(() -> nenhumaTochaCaiu(a, 4, 4));
		a.succeedWhen(() -> {
			a.assertTrue(e.roidos >= 1, "nenhum bloco roído na casa com as tochas do kit (trocas de parede: " + e.trocas + "; rachaduras: "
					+ e.rachadasOnde.size() + "; a fase " + c.fase() + "; " + e.motivo() + ")");
			for (BlockPos t : tochas) {
				a.assertTrue(a.getLevel().getBlockState(a.absolutePos(t)).is(Blocks.WALL_TORCH), "a tocha de " + t.toShortString() + " saiu");
			}
			a.assertTrue(e.trocas == 0, "a luz parada a fez trocar de parede " + e.trocas + " vezes");
			BlockPos onde = e.roidosOnde.get(0);
			medida(String.format(Locale.ROOT, "a casa com as 4 tochas do kit: o 1º bloco roído em %s, %d tiques de roer, no tique %d; trocas %d",
					onde.subtract(a.absolutePos(BlockPos.ZERO)).toShortString(), e.temposDeRoer.get(0), a.getTick(), e.trocas));
			tirar(a, c, j);
		});
	}

	/** A fogueira acesa no meio do cômodo de terra posta: ela espera fora do raio; a fogueira apaga sem lenha e ela chega à parede. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_fogueira", timeoutTicks = 900)
	public void aFogueiraApagaEElaChega(GameTestHelper a) {
		arena(a);
		ServerLevel level = a.getLevel();
		comodo(a, 4, 4, TERRA, true);
		a.setBlock(new BlockPos(4, 0, 4), Blocks.CAMPFIRE.defaultBlockState());
		BlockPos f = a.absolutePos(new BlockPos(4, 0, 4));
		ServerPlayer j = jogador(a, 4.5, 0, 3.5);
		CriaturaDoVirus c = criatura(a, 4, 0, 12, 0x4A05L, 2);
		aoFim(a, 900, c, j);
		int raio = CustosDoCaminho.raioDaFogueira(c.getSemente());
		a.runAfterDelay(1, () -> {
			Fogueiras.definirLenha(level, f, 200);
			cacar(c, j);
		});
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		long[] apagou = {-1};
		double[] maisPerto = {Double.MAX_VALUE};
		a.onEachTick(() -> {
			boolean acesa = CampfireBlock.isLitCampfire(level.getBlockState(f));
			if (acesa) {
				maisPerto[0] = Math.min(maisPerto[0], Math.sqrt(c.blockPosition().distSqr(f)));
				a.assertTrue(e.rachadasOnde.isEmpty(), "ela rachou com a fogueira acesa");
			} else if (apagou[0] < 0) {
				apagou[0] = a.getTick();
			}
		});
		a.succeedWhen(() -> {
			a.assertTrue(apagou[0] >= 0, "a fogueira ainda não apagou");
			a.assertTrue(Fogueiras.lenha(level, f) == 0, "a fogueira apagou por outra razão (ela nunca apaga a fogueira)");
			a.assertTrue(!e.rachadasOnde.isEmpty(), "ela não chegou à parede depois que a fogueira apagou (a fase " + c.fase() + ", em "
					+ c.blockPosition().subtract(a.absolutePos(BlockPos.ZERO)).toShortString() + ", o alvo " + (c.getTarget() != null) + "; " + e.motivo()
					+ ")");
			a.assertTrue(maisPerto[0] >= raio - 1.0, "com a fogueira acesa ela chegou a " + maisPerto[0] + " blocos (o raio " + raio + ")");
			medida(String.format(Locale.ROOT, "a fogueira: o raio %d; ela ficou a ≥ %.1f blocos enquanto acesa; rachou %d tiques depois de apagar", raio,
					maisPerto[0], a.getTick() - apagou[0]));
			tirar(a, c, j);
		});
	}

	// ---------------------------------------------------------------- A. o calor no caminho

	/** O lago de lava não faz bolha: o caminho em volta dele passa rente (a 1 bloco da lava) e nunca sobre ela. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_lava", timeoutTicks = 60)
	public void oLagoDeLavaNaoFazBolha(GameTestHelper a) {
		arena(a);
		for (int x = 2; x <= 5; x++) {
			for (int z = 2; z <= 5; z++) {
				a.setBlock(new BlockPos(x, -1, z), Blocks.LAVA);
			}
		}
		// a largura de 1 coluna (toda criatura, desde o teto da caixa; a semente segue a de antes, pelo larguraSemTeto): o corpo de 2 colunas
		// passaria por cima da borda do lago sem tocar a lava, e a medida ficaria ambígua
		CriaturaDoVirus c = criatura(a, 0, 0, 0, sementeDeTamanho(0x4A06L, 0.98, 0.0), 2);
		aoFim(a, 60, c);
		a.runAfterDelay(5, () -> {
			BlockPos alvo = a.absolutePos(new BlockPos(7, 0, 7));
			Path p = c.getNavigation().createPath(alvo, 0);
			a.assertTrue(p != null && p.canReach(), "sem caminho em volta da lava");
			// o corpo dela no nó: largura × largura colunas a partir dele, para +x e +z (o WalkNodeEvaluator.getBlockPathTypes)
			int w = (int) Math.floor(c.getBbWidth() + 1.0F);
			int perto = Integer.MAX_VALUE;
			for (int i = 0; i < p.getNodeCount(); i++) {
				Node n = p.getNode(i);
				BlockPos rel = new BlockPos(n.x, n.y, n.z).subtract(a.absolutePos(BlockPos.ZERO));
				int x0 = rel.getX();
				int x1 = rel.getX() + w - 1;
				int z0 = rel.getZ();
				int z1 = rel.getZ() + w - 1;
				int dx = Math.max(0, Math.max(2 - x1, x0 - 5));
				int dz = Math.max(0, Math.max(2 - z1, z0 - 5));
				a.assertFalse(dx == 0 && dz == 0, "o corpo dela passa sobre a lava no nó " + rel.toShortString());
				perto = Math.min(perto, Math.max(dx, dz));
			}
			a.assertTrue(perto == 1, "o caminho fez bolha: o corpo dela no mais perto da lava a " + perto + " blocos (a largura " + w + ")");
			medida("a lava: o caminho de " + p.getNodeCount() + " nós passa a 1 bloco dela");
			tirar(a, c);
			a.succeed();
		});
	}

	/**
	 * A META de nós de uma busca em CAMPO ABERTO (PROPOSTA; a 2ª onda da revisão independente, 21/11/2026): o caminho de ~20 blocos que contorna
	 * o raio de uma fogueira acesa ({@link #oCaminhoLongeEnxergaAFogueiraDoDestino}). Em campo aberto a busca pode ir até o teto do jogo (767
	 * nós, {@code PathFinder.java:62-66}): a meta pode falhar. No corredor fechado, não: ele tem ~44 lugares em pé.
	 */
	static final int META_DE_NOS_NO_ABERTO = 500;

	/**
	 * O corredor com a fogueira acesa no meio e o desvio a 8 blocos: ela contorna pelo desvio sem parar na borda (chega do outro lado), e o
	 * caminho nunca entra no raio; os nós e o tempo de cada busca no log. Nenhuma meta de nós aqui (a 2ª onda da revisão independente,
	 * 21/11/2026): o corredor é fechado e tem ~44 lugares em pé, e a busca não passa disso; nem o "≤ 768" de antes nem a meta de 200 podiam
	 * falhar. A meta de nós mora no campo aberto ({@link #META_DE_NOS_NO_ABERTO}).
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_corredor", timeoutTicks = 500)
	public void oCorredorComFogueira(GameTestHelper a) {
		arena(a);
		// o bloco de pedra gerada (x -1 a 15, z 1 a 13, 2 de altura) e os corredores: o reto em z 3, o desvio em z 11, as ligações em x 0 e 14
		for (int x = -1; x <= 15; x++) {
			for (int z = 1; z <= 13; z++) {
				boolean corredor = z == 3 && x >= 0 && x <= 14 || z == 11 && x >= 0 && x <= 14 || (x == 0 || x == 14) && z >= 3 && z <= 11;
				for (int y = 0; y <= 1; y++) {
					a.setBlock(new BlockPos(x, y, z), corredor ? Blocks.AIR.defaultBlockState() : PEDRA);
				}
			}
		}
		a.setBlock(new BlockPos(7, 0, 3), Blocks.CAMPFIRE.defaultBlockState());
		BlockPos f = a.absolutePos(new BlockPos(7, 0, 3));
		CriaturaDoVirus c = criatura(a, 0, 0, 7, sementeDeTamanho(0x4A07L, 0.98, 0.0), 2);
		ServerPlayer j = jogador(a, 14.5, 0, 7.5);
		aoFim(a, 500, c, j);
		int raio = CustosDoCaminho.raioDaFogueira(c.getSemente());
		BlockPos alvo = a.absolutePos(new BlockPos(14, 0, 7));
		long[] saiu = {-1};
		a.runAfterDelay(5, () -> {
			Fogueiras.definirLenha(a.getLevel(), f, 5000);
			Path p = c.getNavigation().createPath(alvo, 0);
			a.assertTrue(p != null && p.canReach(), "sem caminho pelo desvio");
			for (int i = 0; i < p.getNodeCount(); i++) {
				Node n = p.getNode(i);
				a.assertFalse(CustosDoCaminho.dentroDoRaio(n.x, n.y, n.z, f.getX(), f.getY(), f.getZ(), raio), "o caminho entra no raio da fogueira");
			}
			// a caçada (o pacote 1) a leva até o jogador pelo caminho do avaliador nosso; sem ela, o caminho medido mesmo
			cacar(c, j);
			if (c.getNavigation().isDone()) {
				c.getNavigation().moveTo(p, 1.0);
			}
			saiu[0] = a.getTick();
		});
		a.onEachTick(() -> {
			if (saiu[0] >= 0) {
				a.assertFalse(CustosDoCaminho.dentroDoRaio(c.getBlockX(), c.getBlockY(), c.getBlockZ(), f.getX(), f.getY(), f.getZ(), raio),
						"ela entrou no raio da fogueira acesa");
			}
		});
		a.succeedWhen(() -> {
			a.assertTrue(saiu[0] >= 0, "ainda não saiu");
			a.assertTrue(c.position().distanceTo(j.position()) < 2.5, "ainda não chegou ao outro lado");
			AvaliadorDaCriatura av = NavegacaoDaCriatura.avaliador(c);
			medida(String.format(Locale.ROOT, "o corredor com a fogueira (o raio %d): chegou em %d tiques; as buscas: %s", raio, a.getTick() - saiu[0],
					av == null ? "-" : av.medida()));
			tirar(a, c, j);
		});
	}

	/**
	 * O CAMINHO LONGE ENXERGA A FOGUEIRA DO DESTINO (a 2ª onda da revisão independente, 21/11/2026, a regressão do centro único das fontes de
	 * calor): ela com o alvo (o jogador numa caixa de pedra gerada, 30 blocos a leste: o centro das fontes é ele) e um destino 21 blocos a
	 * oeste, com uma fogueira acesa a 7 blocos do destino, no meio do caminho reto, a 14 blocos dela (fora do cubo de ±12 dela e do dele). Sem
	 * a varredura do destino, o caminho passava pelo raio (ela só saía pela FugirDoCalor); agora ele o contorna. A busca em campo aberto fica
	 * na META de {@link #META_DE_NOS_NO_ABERTO} nós (pode falhar: o teto do jogo é 767).
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_fogueira_longe", timeoutTicks = 300)
	public void oCaminhoLongeEnxergaAFogueiraDoDestino(GameTestHelper a) {
		arena(a, -30, -12, 36, 12);
		ServerLevel level = a.getLevel();
		caixa(a, 30, 0, 2, PEDRA, false);
		ServerPlayer j = jogador(a, 30.5, 0, 0.5);
		CriaturaDoVirus c = criatura(a, 0, 0, 0, sementeDeTamanho(0x4A16L, 0.98, 0.0), 2);
		aoFim(a, 300, c, j);
		boolean[] feito = {false};
		a.onEachTick(() -> {
			// a fogueira e o destino contados do lugar dela na hora (ela pode ter andado um passo): a fogueira a 14 blocos a oeste, o destino a 21
			BlockPos dela = c.blockPosition();
			BlockPos f = dela.offset(-14, 0, 0);
			BlockPos destino = dela.offset(-21, 0, 0);
			if (feito[0] || a.getTick() < 5 || !level.isPositionEntityTicking(dela) || !level.isPositionEntityTicking(destino) || !c.onGround()) {
				return;
			}
			feito[0] = true;
			level.setBlock(f, Blocks.CAMPFIRE.defaultBlockState(), Block.UPDATE_ALL);
			Fogueiras.definirLenha(level, f, 5000);
			c.setTarget(j);
			int raio = CustosDoCaminho.raioDaFogueira(c.getSemente());
			// a premissa: a fogueira fora do cubo de ±12 dela e do jogador, e o destino fora do raio dela
			a.assertTrue(Math.max(Math.abs(f.getX() - dela.getX()), Math.abs(f.getZ() - dela.getZ())) > FontesDeCalor.MEIO_LADO, "a fogueira no cubo dela");
			a.assertTrue(Math.abs(f.getX() - j.getBlockX()) > FontesDeCalor.MEIO_LADO, "a fogueira no cubo do jogador");
			a.assertFalse(CustosDoCaminho.dentroDoRaio(destino.getX(), destino.getY(), destino.getZ(), f.getX(), f.getY(), f.getZ(), raio), "o destino no raio");
			Path p = c.getNavigation().createPath(destino, 0);
			a.assertTrue(p != null && p.canReach(), "sem caminho até o destino");
			for (int i = 0; i < p.getNodeCount(); i++) {
				Node n = p.getNode(i);
				a.assertFalse(CustosDoCaminho.dentroDoRaio(n.x, n.y, n.z, f.getX(), f.getY(), f.getZ(), raio),
						"o caminho até o destino longe entra no raio da fogueira acesa perto dele, no nó "
								+ new BlockPos(n.x, n.y, n.z).subtract(a.absolutePos(BlockPos.ZERO)).toShortString() + " (o raio " + raio + ")");
			}
			AvaliadorDaCriatura av = NavegacaoDaCriatura.avaliador(c);
			int nos = av == null ? -1 : av.medida().ultimosNos();
			medida(String.format(Locale.ROOT, "o caminho longe com a fogueira do destino (o raio %d): %d nós, %d visitados; as varreduras do destino %d",
					raio, p.getNodeCount(), nos, av == null ? -1 : av.fontes().varredurasDoDestino()));
			a.assertTrue(nos > 0 && nos <= META_DE_NOS_NO_ABERTO, "a busca em campo aberto passou da meta de " + META_DE_NOS_NO_ABERTO + " nós: " + nos);
			tirar(a, c, j);
			a.succeed();
		});
	}

	/**
	 * Ela prefere o escuro: duas voltas do mesmo tamanho em volta de um bloco de pedra, a do norte com a pedra luminosa no chão (a luz 15), a do
	 * sul a ≥ 12 blocos dela (a luz abaixo de 8): o caminho vai pela do sul.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_escuro", timeoutTicks = 60)
	public void elaPrefereOEscuro(GameTestHelper a) {
		arena(a);
		for (int x = 1; x <= 9; x++) {
			for (int z = 2; z <= 12; z++) {
				for (int y = 0; y <= 1; y++) {
					a.setBlock(new BlockPos(x, y, z), PEDRA);
				}
			}
		}
		for (int x = 0; x <= 10; x++) {
			for (int z = 0; z <= 1; z++) {
				a.setBlock(new BlockPos(x, -1, z), Blocks.GLOWSTONE);
			}
		}
		CriaturaDoVirus c = criatura(a, 0, 0, 7, 0x4A12L, 2);
		aoFim(a, 60, c);
		a.runAfterDelay(10, () -> {
			Path p = c.getNavigation().createPath(a.absolutePos(new BlockPos(10, 0, 7)), 0);
			a.assertTrue(p != null && p.canReach(), "sem caminho em volta do bloco");
			int norte = 0;
			int sul = 0;
			for (int i = 0; i < p.getNodeCount(); i++) {
				int z = p.getNode(i).z - a.absolutePos(BlockPos.ZERO).getZ();
				norte += z <= 3 ? 1 : 0;
				sul += z >= 11 ? 1 : 0;
			}
			medida("o escuro: " + norte + " nós pela volta clara, " + sul + " pela escura");
			a.assertTrue(norte == 0 && sul > 0, "ela foi pelo claro: " + norte + " nós no claro, " + sul + " no escuro");
			tirar(a, c);
			a.succeed();
		});
	}

	/** Dentro do raio de uma fogueira acesa, ela sai (para longe dela) e não volta enquanto queima. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_calor", timeoutTicks = 200)
	public void elaFogeDoCalor(GameTestHelper a) {
		arena(a);
		a.setBlock(new BlockPos(4, 0, 4), Blocks.CAMPFIRE.defaultBlockState());
		ServerPlayer j = jogador(a, 4.5, 0, 22.5);
		CriaturaDoVirus c = criatura(a, 4, 0, 6, 0x4A08L, 2);
		aoFim(a, 200, c, j);
		BlockPos f = a.absolutePos(new BlockPos(4, 0, 4));
		int raio = CustosDoCaminho.raioDaFogueira(c.getSemente());
		a.runAfterDelay(1, () -> {
			Fogueiras.definirLenha(a.getLevel(), f, 5000);
			cacar(c, j);
		});
		a.runAfterDelay(100, () -> {
			a.assertTrue(MetasDoAbrigo.estado(c).fugas >= 1, "ela não fugiu do calor");
			a.assertFalse(CustosDoCaminho.dentroDoRaio(c.getBlockX(), c.getBlockY(), c.getBlockZ(), f.getX(), f.getY(), f.getZ(), raio),
					"ainda no raio da fogueira acesa");
		});
		a.runAfterDelay(160, () -> {
			a.assertFalse(CustosDoCaminho.dentroDoRaio(c.getBlockX(), c.getBlockY(), c.getBlockZ(), f.getX(), f.getY(), f.getZ(), raio),
					"voltou ao raio da fogueira acesa");
			a.assertTrue(CampfireBlock.isLitCampfire(a.getLevel().getBlockState(f)), "a fogueira apagou (ela nunca apaga)");
			tirar(a, c, j);
			a.succeed();
		});
	}

	// ---------------------------------------------------------------- E. as portas e o vidro

	/** A porta de madeira posta, na N1, só apanha: em 12 s ela bate (≥ 4) e a porta segue fechada; nada sai. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_porta_n1", timeoutTicks = 400)
	public void aPortaNaN1SoApanha(GameTestHelper a) {
		arena(a);
		comodo(a, 4, 4, PEDRA, false);
		porta(a, 4, 6, true);
		ServerPlayer j = jogador(a, 4.5, 0, 4.5);
		CriaturaDoVirus c = criatura(a, 4, 0, 10, sementeDeTamanho(0x4A09L, 0.98, 0.0), 1);
		aoFim(a, 400, c, j);
		cacar(c, j);
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		int[] batidas = {0};
		// o evento BATER (107) aos clientes EM CADA batida, no mesmo tique (o contrato do EventosDaCriatura; a 7ª onda, 22/11/2026: antes só se
		// conferia que um tinha saído)
		a.onEachTick(() -> {
			if (e.batidas > batidas[0]) {
				batidas[0] = e.batidas;
				a.assertTrue(c.emitidoEm(EventosDaCriatura.BATER) == a.getLevel().getGameTime(), "a batida " + e.batidas + " da N1 não mandou o BATER (107) no "
						+ "tique dela: o último no " + c.emitidoEm(EventosDaCriatura.BATER) + ", agora " + a.getLevel().getGameTime());
			}
		});
		a.runAfterDelay(300, () -> {
			BlockState s = a.getLevel().getBlockState(a.absolutePos(new BlockPos(4, 0, 6)));
			a.assertTrue(s.is(Blocks.OAK_DOOR) && !s.getValue(DoorBlock.OPEN), "a porta abriu na N1");
			a.assertTrue(e.batidas >= 4, "ela não bateu na porta: " + e.batidas + " (a fase " + c.fase() + "; " + e.motivo() + ")");
			a.assertTrue(e.portas == 0 && e.roidos == 0, "na N1 algo abriu");
			a.assertTrue(batidas[0] >= 4, "o onEachTick não viu as batidas: " + batidas[0]);
			medida("a porta na N1: " + e.batidas + " batidas em 15 s, fechada");
			tirar(a, c, j);
			a.succeed();
		});
	}

	/** Da N2, a porta de madeira posta abre de 6 a 10 s depois da 1ª batida, e fica aberta. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_porta_n2", timeoutTicks = 600)
	public void aPortaNaN2Abre(GameTestHelper a) {
		arena(a);
		comodo(a, 4, 4, PEDRA, false);
		porta(a, 4, 6, true);
		ServerPlayer j = jogador(a, 4.5, 0, 4.5);
		CriaturaDoVirus c = criatura(a, 4, 0, 10, sementeDeTamanho(0x4A0AL, 0.98, 0.0), 2);
		aoFim(a, 600, c, j);
		cacar(c, j);
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		BlockPos p = a.absolutePos(new BlockPos(4, 0, 6));
		long[] primeira = {-1};
		long[] abriu = {-1};
		int[] batidas = {0};
		a.onEachTick(() -> {
			if (primeira[0] < 0 && e.batidas > 0) {
				primeira[0] = a.getTick();
			}
			// o BATER (107) EM CADA batida, no mesmo tique (a 7ª onda, 22/11/2026)
			if (e.batidas > batidas[0]) {
				batidas[0] = e.batidas;
				a.assertTrue(c.emitidoEm(EventosDaCriatura.BATER) == a.getLevel().getGameTime(), "a batida " + e.batidas + " da porta na N2 não mandou o "
						+ "BATER (107) no tique dela: o último no " + c.emitidoEm(EventosDaCriatura.BATER) + ", agora " + a.getLevel().getGameTime());
			}
			BlockState s = a.getLevel().getBlockState(p);
			if (abriu[0] < 0 && s.is(Blocks.OAK_DOOR) && s.getValue(DoorBlock.OPEN)) {
				abriu[0] = a.getTick();
			}
		});
		a.succeedWhen(() -> {
			a.assertTrue(abriu[0] >= 0, "a porta ainda não abriu (batidas: " + e.batidas + "; a fase " + c.fase() + "; " + e.motivo() + ")");
			a.assertTrue(a.getTick() - abriu[0] >= 40, "esperando 2 s de porta aberta");
			BlockState s = a.getLevel().getBlockState(p);
			a.assertTrue(s.is(Blocks.OAK_DOOR) && s.getValue(DoorBlock.OPEN), "a porta fechou de novo");
			long t = abriu[0] - primeira[0];
			medida("a porta na N2: abriu " + t + " tiques depois da 1ª batida");
			a.assertTrue(t >= 115 && t <= 205, "a porta abriu fora de 6 a 10 s: " + t + " tiques");
			a.assertTrue(batidas[0] >= 2, "o onEachTick não viu as batidas da porta: " + batidas[0]);
			tirar(a, c, j);
		});
	}

	/** Uma porta de carvalho (as duas metades) no lugar relativo (x, 0, z), voltada para o sul. */
	private static void porta(GameTestHelper a, int x, int z, boolean posto) {
		BlockState baixo = Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.SOUTH).setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER);
		por(a, x, 0, z, baixo, posto);
		por(a, x, 1, z, baixo.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), posto);
	}

	/** O vidro posto quebra de 1 a 2 s depois da 1ª rachadura (na N2); a janela gerada, nunca. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_vidro", timeoutTicks = 400)
	public void oVidroPostoQuebra(GameTestHelper a) {
		arena(a);
		comodo(a, 4, 4, PEDRA, false);
		por(a, 4, 0, 6, Blocks.GLASS.defaultBlockState(), true);
		por(a, 4, 1, 6, Blocks.GLASS.defaultBlockState(), true);
		por(a, 4, 1, 2, Blocks.GLASS.defaultBlockState(), false);
		ServerPlayer j = jogador(a, 4.5, 0, 4.5);
		CriaturaDoVirus c = criatura(a, 4, 0, 10, 0x4A0BL, 2);
		aoFim(a, 400, c, j);
		cacar(c, j);
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		long[] rachou = {-1};
		long[] quebrou = {-1};
		a.onEachTick(() -> {
			if (rachou[0] < 0 && !e.rachadasOnde.isEmpty()) {
				rachou[0] = a.getTick();
			}
			if (quebrou[0] < 0 && e.vidros > 0) {
				quebrou[0] = a.getTick();
			}
		});
		a.succeedWhen(() -> {
			a.assertTrue(quebrou[0] >= 0, "o vidro posto não quebrou");
			long t = quebrou[0] - rachou[0];
			medida("o vidro posto: quebrou " + t + " tiques depois da 1ª rachadura");
			a.assertTrue(t >= 18 && t <= 42, "o vidro quebrou fora de 1 a 2 s: " + t + " tiques");
			a.assertTrue(a.getLevel().getBlockState(a.absolutePos(new BlockPos(4, 1, 2))).is(Blocks.GLASS), "a janela gerada quebrou");
			tirar(a, c, j);
		});
	}

	/**
	 * O VIDRO DA DECORAÇÃO É VIDRO (a revisão independente, 21/11/2026; o contrato com a S0): o balcão de vidro tem o som de vidro NOSSO
	 * ({@code SonsDosMateriais.VIDRO}, outro objeto que o {@code SoundType.GLASS} do jogo) e não está nas tags de vidro da convenção. Antes ele
	 * caía no roer pela dureza (2,0: de 15 a 30 s); posto pelo jogador, agora quebra como o vidro (de 1 a 2 s); o gerado, nunca.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_sem_criatura", timeoutTicks = 40)
	public void oVidroDaDecoracaoEVidro(GameTestHelper a) {
		chao(a, -2, -3, 10, 10);
		ServerLevel level = a.getLevel();
		Block balcao = BuiltInRegistries.BLOCK.get(new ResourceLocation("devilsden_decoracao", "balcao_de_vidro"));
		a.assertTrue(balcao != Blocks.AIR, "o balcão de vidro da decoração não existe");
		BlockState s = balcao.defaultBlockState();
		a.assertTrue(s.getSoundType() == SonsDosMateriais.tipo(Material.VIDRO), "o balcão não tem o som de vidro da S0: " + s.getSoundType());
		por(a, 3, 0, 3, s, true);
		por(a, 6, 0, 3, s, false);
		BlockPos posto = a.absolutePos(new BlockPos(3, 0, 3));
		BlockPos gerado = a.absolutePos(new BlockPos(6, 0, 3));
		TempoDeRoer.Tipo tipo = TempoDeRoer.tipo(level, posto, level.getBlockState(posto));
		a.assertTrue(tipo == TempoDeRoer.Tipo.VIDRO, "o balcão de vidro posto não conta como vidro: " + tipo);
		float segundos = TempoDeRoer.segundosParaAbrir(level, posto, level.getBlockState(posto));
		a.assertTrue(segundos == (TempoDeRoer.VIDRO_MIN + TempoDeRoer.VIDRO_MAX) / 2.0F, "o balcão posto não quebra de 1 a 2 s: " + segundos);
		a.assertTrue(TempoDeRoer.tipo(level, gerado, level.getBlockState(gerado)) == null, "o balcão gerado se rói");
		medida("o vidro da decoração (o balcão de vidro): posto, " + tipo + " em " + segundos + " s; gerado, nunca");
		a.succeed();
	}

	// ---------------------------------------------------------------- F. as trapaças

	/** O pilar de terra posta (4 de altura) com o jogador em cima: ela rói a base, e a coluna afunda um bloco. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_pilar", timeoutTicks = 500)
	public void oPilarAfunda(GameTestHelper a) {
		arena(a);
		for (int y = 0; y <= 3; y++) {
			por(a, 4, y, 4, TERRA, true);
		}
		ServerPlayer j = jogador(a, 4.5, 4, 4.5);
		CriaturaDoVirus c = criatura(a, 4, 0, 9, 0x4A0CL, 2);
		aoFim(a, 500, c, j);
		cacar(c, j);
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		a.succeedWhen(() -> {
			a.assertTrue(e.roidos >= 1, "a base ainda não foi roída");
			a.assertTrue(a.getLevel().getBlockState(a.absolutePos(new BlockPos(4, 3, 4))).isAir(), "o topo do pilar não desceu");
			a.assertTrue(a.getLevel().getBlockState(a.absolutePos(new BlockPos(4, 0, 4))).is(Blocks.DIRT)
					&& MarcaDoPosto.posto(a.getLevel(), a.absolutePos(new BlockPos(4, 0, 4))), "a base de novo, posta");
			medida("o pilar: afundou depois de " + e.temposDeRoer.get(0) + " tiques de roer");
			tirar(a, c, j);
		});
	}

	/**
	 * O PILAR COM A TOCHA NO TOPO (a revisão independente, 21/11/2026; a decisão do integrador: a luz DESCE junto com a coluna): o pilar de
	 * terra posta (4 de altura) com uma tocha de parede presa no lado do bloco do topo, na N2. Roída a base, a coluna afunda um bloco e a tocha
	 * vai junto, na mesma face, uma altura abaixo, acesa: o pilar não fica de pé por causa da luz (sem zona segura eterna, a Q12 (a)), e ela
	 * não apaga nada (nenhuma tocha cai como item). Antes (o 449c80e6) ela trocava de parede e o pilar ficava de pé.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_pilar_tocha", timeoutTicks = 600)
	public void oPilarComTochaNoTopoAfundaComALuz(GameTestHelper a) {
		arena(a);
		for (int y = 0; y <= 3; y++) {
			por(a, 4, y, 4, TERRA, true);
		}
		a.setBlock(new BlockPos(5, 3, 4), Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.EAST));
		ServerPlayer j = jogador(a, 4.5, 4, 4.5);
		CriaturaDoVirus c = criatura(a, 4, 0, 9, 0x4A0CL, 2);
		aoFim(a, 600, c, j);
		cacar(c, j);
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		a.onEachTick(() -> nenhumaTochaCaiu(a, 4, 4));
		a.succeedWhen(() -> {
			a.assertTrue(e.roidos >= 1, "a base ainda não foi roída (trocas " + e.trocas + "; a fase " + c.fase() + "; " + e.motivo() + ")");
			ServerLevel level = a.getLevel();
			// cada base roída, a coluna afunda um bloco: o topo em 3 - baixou, e a tocha na mesma altura dele, na mesma face
			int baixou = Math.min(e.roidos, 3);
			for (int y = 0; y <= 3; y++) {
				BlockState bloco = level.getBlockState(a.absolutePos(new BlockPos(4, y, 4)));
				a.assertTrue(y <= 3 - baixou ? bloco.is(Blocks.DIRT) : bloco.isAir(), "a coluna não afundou " + baixou + " bloco(s): o y " + y + " é " + bloco);
			}
			BlockPos onde = new BlockPos(5, 3 - baixou, 4);
			BlockState tocha = level.getBlockState(a.absolutePos(onde));
			a.assertTrue(tocha.is(Blocks.WALL_TORCH) && tocha.getValue(WallTorchBlock.FACING) == Direction.EAST && tocha.getLightEmission() > 0,
					"a tocha não desceu com a coluna: em " + onde.toShortString() + " há " + tocha);
			for (int y = 3 - baixou + 1; y <= 3; y++) {
				a.assertTrue(level.getBlockState(a.absolutePos(new BlockPos(5, y, 4))).isAir(), "sobrou luz no lugar de antes: o y " + y);
			}
			medida("o pilar com a tocha no topo: afundou " + baixou + " bloco(s) depois de " + e.temposDeRoer.get(0) + " tiques de roer; a tocha em "
					+ onde.toShortString() + ", acesa; trocas " + e.trocas);
			tirar(a, c, j);
		});
	}

	/**
	 * O PILAR COM A TOCHA E O LUGAR NOVO OCUPADO (a decisão do integrador, 21/11/2026): o mesmo pilar, com um bloco gerado logo abaixo da tocha.
	 * A coluna afunda; a tocha, sem lugar novo, fica no lugar de antes, sem cair como item (ela nunca apaga nada).
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_pilar_tocha_ocupado", timeoutTicks = 600)
	public void oPilarComTochaSemLugarNovoAfundaEATochaFica(GameTestHelper a) {
		arena(a);
		for (int y = 0; y <= 3; y++) {
			por(a, 4, y, 4, TERRA, true);
		}
		BlockPos tocha = new BlockPos(5, 3, 4);
		a.setBlock(tocha, Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.EAST));
		a.setBlock(new BlockPos(5, 2, 4), PEDRA);
		ServerPlayer j = jogador(a, 4.5, 4, 4.5);
		CriaturaDoVirus c = criatura(a, 4, 0, 9, 0x4A0CL, 2);
		aoFim(a, 600, c, j);
		cacar(c, j);
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		a.onEachTick(() -> nenhumaTochaCaiu(a, 4, 4));
		a.succeedWhen(() -> {
			a.assertTrue(e.roidos >= 1, "a base ainda não foi roída (trocas " + e.trocas + "; a fase " + c.fase() + "; " + e.motivo() + ")");
			ServerLevel level = a.getLevel();
			a.assertTrue(level.getBlockState(a.absolutePos(new BlockPos(4, 3, 4))).isAir(), "o topo não desceu");
			BlockState agora = level.getBlockState(a.absolutePos(tocha));
			a.assertTrue(agora.is(Blocks.WALL_TORCH) && agora.getLightEmission() > 0, "a tocha sem lugar novo não ficou no lugar de antes: " + agora);
			a.assertTrue(level.getBlockState(a.absolutePos(new BlockPos(5, 2, 4))).is(Blocks.STONE), "o bloco abaixo da tocha mudou");
			medida("o pilar com a tocha sem lugar novo: afundou, e a tocha ficou no lugar de antes, acesa; trocas " + e.trocas);
			tirar(a, c, j);
		});
	}

	/**
	 * O PILAR COM A TOCHA NA BASE (a decisão do integrador, 21/11/2026: a luz presa na base mantinha o pilar de pé para sempre, a mesma brecha
	 * do achado da tocha, embaixo): o pilar de terra posta (4 de altura) com uma tocha de parede presa no lado da BASE, na N2. A célula que
	 * segura a luz não se rói nas paredes, mas a base do pilar que afunda, sim: a coluna desce para o lugar dela, e a tocha fica no mesmo
	 * lugar, presa no bloco que desceu, acesa. Nenhuma tocha cai como item. Antes (o f96cda5b) não havia brecha: o pilar ficava de pé.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_pilar_tocha_base", timeoutTicks = 600)
	public void oPilarComTochaNaBaseAfunda(GameTestHelper a) {
		arena(a);
		for (int y = 0; y <= 3; y++) {
			por(a, 4, y, 4, TERRA, true);
		}
		BlockPos tocha = new BlockPos(5, 0, 4);
		a.setBlock(tocha, Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.EAST));
		ServerPlayer j = jogador(a, 4.5, 4, 4.5);
		CriaturaDoVirus c = criatura(a, 4, 0, 9, 0x4A0CL, 2);
		aoFim(a, 600, c, j);
		cacar(c, j);
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		a.onEachTick(() -> nenhumaTochaCaiu(a, 4, 4));
		a.succeedWhen(() -> {
			a.assertTrue(e.roidos >= 1, "a base com a tocha ainda não foi roída (trocas " + e.trocas + "; a fase " + c.fase() + "; " + e.motivo() + ")");
			ServerLevel level = a.getLevel();
			int baixou = Math.min(e.roidos, 3);
			for (int y = 0; y <= 3; y++) {
				BlockState bloco = level.getBlockState(a.absolutePos(new BlockPos(4, y, 4)));
				a.assertTrue(y <= 3 - baixou ? bloco.is(Blocks.DIRT) : bloco.isAir(), "a coluna não afundou " + baixou + " bloco(s): o y " + y + " é " + bloco);
			}
			BlockState agora = level.getBlockState(a.absolutePos(tocha));
			a.assertTrue(agora.is(Blocks.WALL_TORCH) && agora.getValue(WallTorchBlock.FACING) == Direction.EAST && agora.getLightEmission() > 0,
					"a tocha da base não ficou no lugar, presa no bloco que desceu: " + agora);
			medida("o pilar com a tocha na base: afundou " + baixou + " bloco(s) depois de " + e.temposDeRoer.get(0) + " tiques de roer; a tocha no "
					+ "mesmo lugar, acesa; trocas " + e.trocas);
			tirar(a, c, j);
		});
	}

	/**
	 * O PILAR COM A FOGUEIRA ACESA NO TOPO (a decisão do integrador, 21/11/2026): a coluna de terra posta (8 de altura: a fogueira fica a mais
	 * de 6 blocos de onde ela rói, fora de qualquer raio) com a fogueira acesa em cima do topo, na N2. Roída a base, a coluna afunda, e a
	 * fogueira desce uma altura junto, acesa, com a MESMA lenha (os dados da entidade de bloco vão com ela; a fogueira nova começaria com a de
	 * 3 a 6 min). Nenhum item cai.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_pilar_fogueira", timeoutTicks = 700)
	public void oPilarComAFogueiraNoTopoAfundaComALenha(GameTestHelper a) {
		arena(a);
		ServerLevel level = a.getLevel();
		for (int y = 0; y <= 7; y++) {
			por(a, 4, y, 4, TERRA, true);
		}
		a.setBlock(new BlockPos(4, 8, 4), Blocks.CAMPFIRE.defaultBlockState());
		BlockPos antes = a.absolutePos(new BlockPos(4, 8, 4));
		BlockPos depois = a.absolutePos(new BlockPos(4, 7, 4));
		ServerPlayer j = jogador(a, 4.5, 9, 4.5);
		CriaturaDoVirus c = criatura(a, 4, 0, 11, 0x4A0CL, 2);
		aoFim(a, 700, c, j);
		a.runAfterDelay(1, () -> {
			Fogueiras.definirLenha(level, antes, 20_000);
			cacar(c, j);
		});
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		int[] ultima = {-1};
		a.onEachTick(() -> {
			nenhumItemCaiu(a, 4, 4);
			if (level.getBlockState(antes).is(Blocks.CAMPFIRE)) {
				ultima[0] = Fogueiras.lenha(level, antes);
			}
		});
		a.succeedWhen(() -> {
			a.assertTrue(e.roidos >= 1, "a base ainda não foi roída (trocas " + e.trocas + "; a fase " + c.fase() + "; " + e.motivo() + ")");
			a.assertTrue(level.getBlockState(antes).isAir(), "a fogueira não saiu do lugar de antes: " + level.getBlockState(antes));
			BlockState f = level.getBlockState(depois);
			a.assertTrue(f.is(Blocks.CAMPFIRE) && CampfireBlock.isLitCampfire(f), "a fogueira não desceu acesa: " + f);
			int lenha = Fogueiras.lenha(level, depois);
			a.assertTrue(ultima[0] > 15_000 && lenha <= ultima[0] && lenha >= ultima[0] - 20, "a lenha não desceu com a fogueira: " + lenha
					+ " (antes de afundar, " + ultima[0] + ")");
			medida("o pilar com a fogueira no topo: afundou depois de " + e.temposDeRoer.get(0) + " tiques de roer; a fogueira acesa uma altura "
					+ "abaixo, a lenha " + lenha + " (antes " + ultima[0] + ")");
			tirar(a, c, j);
		});
	}

	/** O buraco 1 × 1 × 2 com o jogador dentro e o tampão de terra posta em cima (N2): ela rói o tampão e o caminho chega a ele. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_buraco", timeoutTicks = 500)
	public void oBuracoTampadoSeRoi(GameTestHelper a) {
		arena(a);
		a.setBlock(new BlockPos(4, -1, 4), Blocks.AIR);
		a.setBlock(new BlockPos(4, -2, 4), Blocks.AIR);
		por(a, 4, 0, 4, TERRA, true);
		ServerPlayer j = jogador(a, 4.5, -2, 4.5);
		CriaturaDoVirus c = criatura(a, 4, 0, 8, sementeDeTamanho(0x4A0DL, 0.98, 0.0), 2);
		aoFim(a, 500, c, j);
		cacar(c, j);
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		a.succeedWhen(() -> {
			a.assertTrue(e.roidos >= 1 && a.getLevel().getBlockState(a.absolutePos(new BlockPos(4, 0, 4))).isAir(), "o tampão não foi roído");
			Path p = c.getNavigation().createPath(j, 0);
			a.assertTrue(p != null && p.canReach(), "o buraco aberto e ela sem caminho até ele");
			medida("o buraco tampado: o tampão saiu em " + e.temposDeRoer.get(0) + " tiques");
			tirar(a, c, j);
		});
	}

	/** O buraco com o tampão GERADO (sem marca), N2: ela cava e sai ao lado do jogador (o chão mole a ≤ 2 blocos). */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_buraco_cava", timeoutTicks = 400)
	public void oBuracoSemTampaoPostoElaCava(GameTestHelper a) {
		arena(a);
		a.setBlock(new BlockPos(4, -1, 4), Blocks.AIR);
		a.setBlock(new BlockPos(4, -2, 4), Blocks.AIR);
		por(a, 4, 0, 4, TERRA, false);
		ServerPlayer j = jogador(a, 4.5, -2, 4.5);
		CriaturaDoVirus c = criatura(a, 4, 0, 8, 0x4A0EL, 2);
		aoFim(a, 400, c, j);
		cacar(c, j);
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		a.succeedWhen(() -> {
			a.assertTrue(e.cavadas >= 1, "ela não cavou");
			a.assertFalse(PonteDaEntidade.enterrando(c), "ainda se enterrando");
			double d = Math.sqrt(c.distanceToSqr(j));
			a.assertTrue(d <= 2.6, "saiu longe do jogador: " + d);
			a.assertTrue(a.getLevel().getBlockState(a.absolutePos(new BlockPos(4, 0, 4))).is(Blocks.DIRT), "o tampão gerado saiu");
			medida(String.format(Locale.ROOT, "o buraco sem tampão posto: ela cavou e saiu a %.1f blocos do jogador", d));
			tirar(a, c, j);
		});
	}

	/**
	 * O túnel de 1 de altura na pedra gerada, N2, com a semente cuja caixa rastejando passa de 1,05 (não cabe): ela se enterra e sai ao lado
	 * do jogador. Abaixo da escala 0,8 a caixa fica abaixo de 1 bloco, e ela entra andando.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_tunel", timeoutTicks = 400)
	public void oTunelDeUmDeAltura(GameTestHelper a) {
		arena(a);
		for (int x = 2; x <= 9; x++) {
			for (int z = 2; z <= 6; z++) {
				for (int y = 0; y <= 1; y++) {
					boolean tunel = z == 4 && y == 0 && x <= 7;
					a.setBlock(new BlockPos(x, y, z), tunel ? Blocks.AIR.defaultBlockState() : PEDRA);
				}
			}
		}
		ServerPlayer j = jogador(a, 7.5, 0, 4.5);
		CriaturaDoVirus c = criatura(a, 0, 0, 4, sementeDeTamanho(0x4A0FL, 9.0, 1.05), 2);
		aoFim(a, 400, c, j);
		cacar(c, j);
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		a.succeedWhen(() -> {
			a.assertTrue(e.cavadas >= 1, "ela não se enterrou");
			a.assertFalse(PonteDaEntidade.enterrando(c), "ainda se enterrando");
			double d = Math.sqrt(c.distanceToSqr(j));
			a.assertTrue(d <= 2.6, "saiu longe do jogador: " + d);
			medida(String.format(Locale.ROOT, "o túnel de 1 de altura: ela saiu a %.1f blocos do jogador", d));
			tirar(a, c, j);
		});
	}

	// ---------------------------------------------------------------- G. o que ela sabe (a revisão independente, 21/11/2026)

	/**
	 * Começa a PROCURA quando os chunks dela e da pista já tiquetam (o jogador de teste os carrega em volta dele; o lugar a dezenas de blocos da
	 * estrutura leva alguns tiques): o alvo é ele (o diretor põe assim, e a perda não o tira), a ordem PROCURAR e a pista. Devolve o tique do
	 * começo, ou -1 se ainda não.
	 */
	private static long comecarAProcura(GameTestHelper a, CriaturaDoVirus c, ServerPlayer j, BlockPos pista, long[] comecou) {
		if (comecou[0] < 0 && a.getLevel().isPositionEntityTicking(c.blockPosition()) && a.getLevel().isPositionEntityTicking(pista)) {
			c.setTarget(j);
			c.ordenar(Ordem.PROCURAR);
			c.darPista(pista);
			comecou[0] = a.getTick();
		}
		return comecou[0];
	}

	/**
	 * NA PROCURA, ELA NÃO SABE ONDE ELE ESTÁ (a revisão independente, 21/11/2026; a regra da caça, lista-v4p1: "a criatura só sabe o que
	 * percebe"): o jogador numa caixa de pedregulho posto a 25 blocos, ela na PROCURA (N2) com a pista a 20 blocos do outro lado. Antes, o
	 * abrigo planejava a brecha até o lugar de verdade dele (o getTarget, que a perda não tira) e ela ia roer a caixa sem vista, som nem faro;
	 * agora o abrigo e o cavar agem sobre a pista. Em 600 tiques: nenhuma batida, rachadura ou cavada antes de ela o perceber, e ela foi à pista.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_procura", timeoutTicks = 900)
	public void naProcuraElaNaoSabeOndeEleEsta(GameTestHelper a) {
		arena(a, -30, -12, 30, 12);
		caixa(a, 25, 0, 3, PEDREGULHO, true);
		ServerPlayer j = jogador(a, 25.5, 0, 0.5);
		CriaturaDoVirus c = criatura(a, 0, 0, 0, sementeDeTamanho(0x4A14L, 9.0, 0.0), 2);
		aoFim(a, 900, c, j);
		BlockPos pista = a.absolutePos(new BlockPos(-20, 0, 0));
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		long[] comecou = {-1};
		long[] percebeu = {-1};
		double[] maisPerto = {Double.MAX_VALUE};
		a.onEachTick(() -> {
			if (comecarAProcura(a, c, j, pista, comecou) < 0) {
				return;
			}
			if (percebeu[0] < 0 && c.caca().alvoVisto()) {
				percebeu[0] = a.getTick();
			}
			maisPerto[0] = Math.min(maisPerto[0], Math.sqrt(c.blockPosition().distSqr(pista)));
			if (percebeu[0] < 0) {
				a.assertTrue(e.batidas == 0 && e.rachadasOnde.isEmpty() && e.cavadas == 0, "sem percebê-lo, ela foi à caixa dele: batidas "
						+ e.batidas + ", rachaduras " + e.rachadasOnde + ", cavadas " + e.cavadas + " (a fase " + c.fase() + ", em "
						+ c.blockPosition().subtract(a.absolutePos(BlockPos.ZERO)).toShortString() + ")");
			}
		});
		a.succeedWhen(() -> {
			a.assertTrue(comecou[0] >= 0, "os chunks dela e da pista ainda não tiquetam");
			a.assertTrue(a.getTick() - comecou[0] >= 600, "esperando 600 tiques de PROCURA");
			a.assertTrue(maisPerto[0] <= 8.0, "ela não foi à pista: o mais perto a " + maisPerto[0] + " blocos (a fase " + c.fase() + ")");
			medida(String.format(Locale.ROOT, "a PROCURA longe dele: em 600 tiques, %d batidas, %d rachaduras e %d cavadas; percebeu %s; a pista a "
					+ "%.1f blocos no mais perto", e.batidas, e.rachadasOnde.size(), e.cavadas, percebeu[0] < 0 ? "nunca" : "no tique " + percebeu[0],
					maisPerto[0]));
			tirar(a, c, j);
		});
	}

	/**
	 * AS FONTES DE CALOR SE REFAZEM A CADA 10 TIQUES (a revisão independente, 21/11/2026): na PROCURA longe dele (a caixa de pedra gerada a 36
	 * blocos, fora do alcance do abrigo; a pista a 16 do outro lado), o alvo do caminho fica a dezenas de blocos do jogador. Antes, o tique da
	 * navegação passava o alvo do caminho e a saída de emergência passava o jogador: o centro trocava a cada chamada e a lista se refazia
	 * ~1 vez por tique; agora um centro só (o jogador, quando ela tem alvo). De 300 tiques, no máximo 300 / 10 + 6 varreduras.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_fontes", timeoutTicks = 700)
	public void asFontesSeRefazemACada10Tiques(GameTestHelper a) {
		arena(a, -30, -12, 40, 12);
		caixa(a, 36, 0, 2, PEDRA, false);
		ServerPlayer j = jogador(a, 36.5, 0, 0.5);
		CriaturaDoVirus c = criatura(a, 0, 0, 0, sementeDeTamanho(0x4A15L, 9.0, 0.0), 2);
		aoFim(a, 700, c, j);
		BlockPos pista = a.absolutePos(new BlockPos(-16, 0, 0));
		long[] comecou = {-1};
		int[] antes = {-1};
		int[] depois = {-1};
		double[] maisPerto = {Double.MAX_VALUE};
		a.onEachTick(() -> {
			if (comecarAProcura(a, c, j, pista, comecou) < 0) {
				return;
			}
			maisPerto[0] = Math.min(maisPerto[0], Math.sqrt(c.blockPosition().distSqr(pista)));
			// a lista sem pedir a atualização (o NavegacaoDaCriatura.fontes a pede com o centro do alvo: a medida não pode mexer no que mede)
			AvaliadorDaCriatura av = NavegacaoDaCriatura.avaliador(c);
			FontesDeCalor f = av == null ? null : av.fontes();
			long t = a.getTick() - comecou[0];
			if (f != null && t == 60) {
				antes[0] = f.varreduras();
			} else if (f != null && t == 360) {
				depois[0] = f.varreduras();
			}
		});
		a.succeedWhen(() -> {
			a.assertTrue(comecou[0] >= 0, "os chunks dela e da pista ainda não tiquetam");
			a.assertTrue(antes[0] >= 0 && depois[0] >= 0, "esperando 360 tiques de PROCURA");
			a.assertTrue(maisPerto[0] <= 8.0, "ela não andou até a pista: o mais perto a " + maisPerto[0] + " blocos (a fase " + c.fase() + ")");
			AvaliadorDaCriatura av = NavegacaoDaCriatura.avaliador(c);
			FontesDeCalor f = av == null ? null : av.fontes();
			int n = depois[0] - antes[0];
			medida(String.format(Locale.ROOT, "as fontes de calor: %d varreduras em 300 tiques (%.2f por tique), %.0f µs por varredura", n, n / 300.0,
					f == null ? 0.0 : f.mediaMicros()));
			a.assertTrue(n <= 300 / FontesDeCalor.REFAZ_A_CADA + 6, "as fontes se refizeram " + n + " vezes em 300 tiques (a meta: a cada "
					+ FontesDeCalor.REFAZ_A_CADA + " tiques)");
			tirar(a, c, j);
		});
	}

	/** As flechas do alto: o jogador num pilar gerado a acerta; ela se enterra e sai do outro lado dele. */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_flechas", timeoutTicks = 300)
	public void asFlechasDoAlto(GameTestHelper a) {
		arena(a);
		for (int y = 0; y <= 3; y++) {
			por(a, 4, y, 4, PEDRA, false);
		}
		ServerPlayer j = jogador(a, 4.5, 4, 4.5);
		CriaturaDoVirus c = criatura(a, 4, 0, 9, 0x4A10L, 1);
		aoFim(a, 300, c, j);
		cacar(c, j);
		Vec3[] antes = new Vec3[1];
		a.runAfterDelay(5, () -> {
			antes[0] = c.position();
			Arrow flecha = new Arrow(a.getLevel(), j);
			c.hurt(a.getLevel().damageSources().arrow(flecha, j), 1.0F);
			flecha.discard();
		});
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		a.succeedWhen(() -> {
			a.assertTrue(e.flechas >= 1, "ela não se enterrou depois da flecha");
			a.assertFalse(PonteDaEntidade.enterrando(c), "ainda se enterrando");
			Vec3 dele = j.position().multiply(1.0, 0.0, 1.0);
			Vec3 de = antes[0].multiply(1.0, 0.0, 1.0).subtract(dele);
			Vec3 agora = c.position().multiply(1.0, 0.0, 1.0).subtract(dele);
			a.assertTrue(de.dot(agora) < 0.0, "não saiu do outro lado: antes " + de + ", agora " + agora);
			medida(String.format(Locale.ROOT, "as flechas do alto: saiu a %.1f blocos do jogador, do outro lado", agora.length()));
			tirar(a, c, j);
		});
	}

	/**
	 * A saída de emergência: o corredor de 1 de largura (pedra gerada) com um alçapão fechado, embaixo, na altura da cabeça dela (o caminho do
	 * jogo o atravessa: o alçapão é passagem para ele; a caixa dela, de 1,25, bate nele). Presa por 2 s, ela se enterra e sai a 16 a 24 blocos
	 * do jogador, fora da vista dele. O caminho refeito (a caçada do pacote 1) dá no mesmo alçapão.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_saida", timeoutTicks = 400)
	public void aSaidaDeEmergencia(GameTestHelper a) {
		arena(a);
		// o corredor fechado atrás dela (z 8): o único caminho é pelo alçapão; ela não tem para onde rondar
		for (int z = 2; z <= 8; z++) {
			for (int y = 0; y <= 2; y++) {
				a.setBlock(new BlockPos(3, y, z), PEDRA);
				a.setBlock(new BlockPos(5, y, z), PEDRA);
				a.setBlock(new BlockPos(4, y, z), z == 8 ? PEDRA : Blocks.AIR.defaultBlockState());
			}
		}
		a.setBlock(new BlockPos(4, 1, 6), Blocks.OAK_TRAPDOOR.defaultBlockState());
		ServerPlayer j = jogador(a, 4.5, 0, 0.5);
		CriaturaDoVirus c = criatura(a, 4, 0, 7, sementeDeTamanho(0x4A11L, 0.98, 1.05), 2);
		aoFim(a, 400, c, j);
		cacar(c, j);
		a.runAfterDelay(2, () -> c.getNavigation().moveTo(j, 1.0));
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		a.succeedWhen(() -> {
			a.assertTrue(e.saidas >= 1, "presa e sem a saída de emergência (presa: " + e.tiquesPresa + " tiques)");
			a.assertFalse(PonteDaEntidade.enterrando(c), "ainda se enterrando");
			double d = Math.sqrt(c.distanceToSqr(j));
			a.assertTrue(d >= 15.0 && d <= 25.5, "saiu fora de 16 a 24 blocos: " + d);
			a.assertFalse(Visao.viu(j, c), "saiu à vista do jogador");
			medida(String.format(Locale.ROOT, "a saída de emergência: presa %d tiques; saiu a %.1f blocos, fora da vista", e.tiquesPresa, d));
			tirar(a, c, j);
		});
	}

	/**
	 * O "FORA DA VISTA" DA SAÍDA DE EMERGÊNCIA É O DA TELA (a revisão independente, 21/11/2026, o pedido do integrador): um lugar a ~70° do
	 * olhar conta como visto (o cone de 80° do {@code LugarDeNascer.naTela}, o mesmo da V5 no tirar do mundo e no nascer); a ~84°, não. Os 60°
	 * de antes (a {@code Visao.viu}) deixavam a saída sair dentro da tela com o FOV de 90 a 110 ou numa tela 21:9.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v4a_sem_criatura", timeoutTicks = 40)
	public void oForaDaVistaDaSaidaEOForaDaTela(GameTestHelper a) {
		chao(a, -2, -3, 14, 14);
		ServerPlayer j = jogador(a, 1.5, 0, 1.5);
		aoFim(a, 40, j);
		a.runAfterDelay(1, () -> {
			// ele olha para o sul (+z); os lugares na altura do olho, a ~9 blocos
			Vec3 olho = j.getEyePosition();
			Vec3 olhar = j.getViewVector(1.0F);
			BlockPos a70 = a.absolutePos(new BlockPos(9, 1, 4));
			BlockPos a84 = a.absolutePos(new BlockPos(10, 1, 2));
			double g70 = graus(olho, olhar, a70);
			double g84 = graus(olho, olhar, a84);
			a.assertTrue(g70 > 65.0 && g70 < 75.0, "o lugar de ~70° está a " + g70 + "°");
			a.assertTrue(g84 > 80.5 && g84 < 89.0, "o lugar de ~84° está a " + g84 + "°");
			a.assertTrue(LugaresDeSair.visto(j, a70), "o lugar a " + g70 + "° do olhar, dentro da tela, não conta como visto");
			a.assertFalse(LugaresDeSair.visto(j, a84), "o lugar a " + g84 + "° do olhar, fora da tela, conta como visto");
			medida(String.format(Locale.ROOT, "o fora da vista da saída: o lugar a %.1f° conta como visto (os 60° da Visao: %b); a %.1f°, não", g70,
					Visao.viu(j, Vec3.atCenterOf(a70).add(0.0, 0.1, 0.0)), g84));
			tirar(a, j);
			a.succeed();
		});
	}

	/** O ângulo, em graus, entre o olhar e o ponto que o {@code LugaresDeSair.visto} confere (o meio do bloco, 0,1 acima). */
	private static double graus(Vec3 olho, Vec3 olhar, BlockPos p) {
		Vec3 ate = Vec3.atCenterOf(p).add(0.0, 0.1, 0.0).subtract(olho).normalize();
		return Math.toDegrees(Math.acos(Math.max(-1.0, Math.min(1.0, ate.dot(olhar)))));
	}
}
