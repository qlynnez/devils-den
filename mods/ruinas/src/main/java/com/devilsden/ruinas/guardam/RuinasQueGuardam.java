package com.devilsden.ruinas.guardam;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import com.devilsden.ruinas.DevilsDenRuinas;
import com.devilsden.ruinas.guardam.CandidatosDasRuinas.Candidato;
import com.devilsden.ruinas.guardam.CandidatosDasRuinas.Forma;
import com.devilsden.ruinas.loot.Vasculhar;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;

/**
 * AS RUÍNAS GUARDAM (a frente L3 da Alpha jogável, 20/11/2026; a lista em docs/design/estudos/alpha-jogavel/lista-l3.md): o clique num bloco
 * das Ruínas que guarda (o {@link CandidatosDasRuinas}) chama o {@link Vasculhar} da L0 com a tabela e a chance da forma, no bloco-chave do
 * grupo (a porta do contêiner, a banca de jornal, a caçamba de entulho e o guichê são de vários blocos: um sorteio só); depois, a forma
 * aberta do desenho, ou a marca no anexo do chunk.
 * <p>
 * O clique vem pelo {@code UseBlockCallback} da Fabric API, nesta classe à parte: nenhum {@code Blocos*.java} muda (os auxiliares de som são
 * da S0). O callback roda antes do {@code use} do bloco e antes da conferência do espectador (o javadoc dele): aqui se confere o espectador,
 * a mão de trás e o agachado com item (como o {@code ServerPlayerGameMode.useItemOn} faz com o {@code use}).
 * <p>
 * CONTRA O ABUSO: o lugar onde o jogador põe um bloco que guarda nasce marcado pela marca central do Vasculhar (o gancho de colocação da
 * L0 para a tag devilsden_ruinas:vasculhaveis, desde o 86a3e79f; a ressalva da L3 de 20/11/2026): o item põe a forma 0, que é a fechada da
 * caixa militar, e quebrar a aberta e pô-la de novo daria o loot outra vez. O Vasculhar confere a marca do anexo antes de tudo, também nos
 * blocos que se vasculham pela forma; nos grupos, o revirar confere e marca o grupo inteiro, porque a chave do grupo cai fora do lugar posto
 * (a revisão independente de 21/11/2026). Só o que a geração pôs guarda.
 */
public final class RuinasQueGuardam {
	/** O que o clique deu. */
	public enum Resultado {
		/** soltou ao menos uma pilha */
		ACHOU,
		/** vasculhado agora, sem nada */
		NADA,
		/** o lugar já tinha sido vasculhado */
		JA_VASCULHADO
	}

	/**
	 * O lugar que se vasculha.
	 *
	 * @param chave  o bloco-chave (o sorteio e a marca)
	 * @param forma  a forma que guarda
	 * @param saida  a face por onde o achado sai
	 * @param grupo  os blocos do lugar (a chave primeiro); os que passam à forma aberta
	 * @param bloco  o bloco
	 */
	public record Alvo(BlockPos chave, Forma forma, Direction saida, List<BlockPos> grupo, Block bloco, Candidato candidato) {
	}

	/**
	 * As mensagens do vasculhar ao jogador, pelas chaves de tradução (a revisão independente de 21/11/2026: nada fixo em português). As chaves
	 * são as do Vasculhar da L0, que as escreve no en_us.json e no pt_br.json das Ruínas (a decisão do integrador): as mesmas duas mensagens.
	 */
	public static final String MENSAGEM_NADA = Vasculhar.MENSAGEM_NADA;
	public static final String MENSAGEM_JA_REVIRADO = Vasculhar.MENSAGEM_JA_REVIRADO;

	/** O índice dos blocos que guardam (feito uma vez, quando a classe interna carrega: depois do registro dos blocos). */
	private static final class Indice {
		static final Map<Block, Candidato> POR_BLOCO = montar();

		private static Map<Block, Candidato> montar() {
			Map<Block, Candidato> m = new IdentityHashMap<>();
			for (Candidato c : CandidatosDasRuinas.queGuardam()) {
				ResourceLocation id = new ResourceLocation(DevilsDenRuinas.MOD_ID, c.id());
				Block b = BuiltInRegistries.BLOCK.get(id);
				if (b == Blocks.AIR) {
					DevilsDenRuinas.LOGGER.warn("[ruinas guardam] o bloco {} não está no registro", id);
					continue;
				}
				m.put(b, c);
			}
			return Collections.unmodifiableMap(m);
		}
	}

	private RuinasQueGuardam() {
	}

	/** Liga o clique (no onInitialize das Ruínas, depois dos blocos). */
	public static void registrar() {
		UseBlockCallback.EVENT.register(RuinasQueGuardam::aoUsar);
	}

	/** Os blocos que guardam (o índice). */
	public static Map<Block, Candidato> blocos() {
		return Indice.POR_BLOCO;
	}

	private static InteractionResult aoUsar(Player jogador, Level level, InteractionHand mao, BlockHitResult acerto) {
		if (jogador.isSpectator()) {
			return InteractionResult.PASS;
		}
		if (mao == InteractionHand.MAIN_HAND && !agachadoComItem(jogador)) {
			Alvo alvo = alvo(level, acerto.getBlockPos(), acerto.getDirection());
			if (alvo != null) {
				if (!(level instanceof ServerLevel servidor)) {
					// o cliente não sabe da marca do anexo: o braço, e o pacote vai ao servidor
					return InteractionResult.SUCCESS;
				}
				Resultado r = revirar(servidor, alvo, jogador, alvo.forma().chance());
				if (r == Resultado.NADA) {
					jogador.displayClientMessage(Component.translatable(MENSAGEM_NADA), true);
				} else if (r == Resultado.JA_VASCULHADO) {
					jogador.displayClientMessage(Component.translatable(MENSAGEM_JA_REVIRADO), true);
				}
				return InteractionResult.CONSUME;
			}
		}
		return InteractionResult.PASS;
	}

	/** O agachado com algo na mão não usa o bloco (o ServerPlayerGameMode.useItemOn, as linhas 319-320): põe o item. */
	private static boolean agachadoComItem(Player jogador) {
		return jogador.isSecondaryUseActive() && (!jogador.getMainHandItem().isEmpty() || !jogador.getOffhandItem().isEmpty());
	}

	/**
	 * O lugar que se vasculha no bloco em 'pos', ou null se o bloco (ou a forma dele) não guarda.
	 *
	 * @param face a face clicada (na porta do contêiner, só a da porta vale); null: qualquer uma (o comando do dev)
	 */
	@Nullable
	public static Alvo alvo(Level level, BlockPos pos, @Nullable Direction face) {
		BlockState estado = level.getBlockState(pos);
		Candidato c = Indice.POR_BLOCO.get(estado.getBlock());
		if (c == null) {
			return null;
		}
		Forma forma = forma(c, estado);
		if (forma == null) {
			return null;
		}
		Block bloco = estado.getBlock();
		Direction clicada = face != null ? face : Direction.UP;
		return switch (c.grupo()) {
			case UM -> new Alvo(pos.immutable(), forma, saida(c, estado, clicada), List.of(pos.immutable()), bloco, c);
			case DUAS_ALTURAS -> {
				// o de cima aponta para o de baixo (se o de baixo ainda é ele: senão, o próprio)
				boolean cima = "true".equals(valor(estado, "cima")) && level.getBlockState(pos.below()).is(bloco);
				BlockPos chave = cima ? pos.below() : pos.immutable();
				yield new Alvo(chave, forma, saida(c, estado, clicada), List.of(chave, chave.above()), bloco, c);
			}
			case GRADE_3X2 -> grade(level, pos, estado, forma, c, clicada);
			case PORTA_DO_CONTEINER -> portaDoConteiner(level, pos, estado, forma, c, face);
		};
	}

	/** A forma que guarda do estado (a primeira da lista que bate), ou null. */
	@Nullable
	public static Forma forma(Candidato c, BlockState estado) {
		for (Forma f : c.formas()) {
			if (f.propriedade() == null) {
				return f;
			}
			if (f.guarda(valor(estado, f.propriedade()))) {
				return f;
			}
		}
		return null;
	}

	/**
	 * Vasculha o lugar (no servidor): se qualquer bloco do grupo já tem a marca, "já revirado"; senão, o Vasculhar da L0 no bloco-chave, com
	 * a chance dada; no bloco de um só com a forma aberta, o Vasculhar a põe; no grupo, TODOS os blocos dele ficam marcados no anexo e os que
	 * ainda guardam passam à forma aberta (se o desenho a tem).
	 */
	public static Resultado revirar(ServerLevel level, Alvo alvo, @Nullable Player jogador, double chance) {
		// o GRUPO INTEIRO na conferência (a revisão independente de 21/11/2026, o achado 0 confirmado pelo cético): o bloco posto à mão nasce
		// marcado pelo gancho da L0 no lugar dele, mas a chave do grupo (a banca, a caçamba de entulho, o guichê de cima, a porta do contêiner
		// com um bloco quebrado) cai em outro lugar, que ninguém marcou; o bloco clicado está sempre no próprio grupo
		for (BlockPos p : alvo.grupo()) {
			if (Vasculhar.jaVasculhado(level, p)) {
				return Resultado.JA_VASCULHADO;
			}
		}
		// a porta do contêiner só sorteia INTEIRA: as 4 posições são a porta FECHADA, virada para o mesmo lado (a decisão do integrador de
		// 21/11/2026, a reverificação): na pilha com o de baixo aberto (18% por nível no pátio) ou com a chapa do lado (a indústria), quebrar o
		// bloco mais baixo desloca os pares da coluna, e a porta fechada de cima viraria dois grupos sem marca, dois sorteios
		if (alvo.candidato().grupo() == CandidatosDasRuinas.Grupo.PORTA_DO_CONTEINER && !portaInteira(level, alvo)) {
			return Resultado.JA_VASCULHADO;
		}
		Forma f = alvo.forma();
		BlockState daChave = level.getBlockState(alvo.chave());
		boolean grupo = alvo.grupo().size() > 1;
		BlockState aberta = !grupo && f.aberta() != null && daChave.is(alvo.bloco()) ? comValor(daChave, f.propriedade(), f.aberta()) : null;
		Vasculhar.Resultado r = Vasculhar.vasculhar(level, alvo.chave(), jogador, alvo.saida(), f.tabela(), chance, aberta);
		if (r == Vasculhar.Resultado.JA_VASCULHADO) {
			return Resultado.JA_VASCULHADO;
		}
		if (grupo) {
			// e o grupo inteiro na marca: nenhum pedaço vira a chave de um sorteio novo (o guichê de cima, a porta com a paridade mudada)
			for (BlockPos p : alvo.grupo()) {
				Vasculhar.marcarComoVasculhado(level, p);
			}
		}
		if (grupo && f.aberta() != null) {
			for (BlockPos p : alvo.grupo()) {
				BlockState s = level.getBlockState(p);
				if (s.is(alvo.bloco()) && f.guarda(valor(s, f.propriedade())) && mesmaFrente(s, daChave)) {
					level.setBlock(p, comValor(s, f.propriedade(), f.aberta()), Block.UPDATE_ALL);
				}
			}
		}
		tocarSom(level, alvo.chave(), daChave.is(alvo.bloco()) ? daChave : alvo.bloco().defaultBlockState());
		return r == Vasculhar.Resultado.ACHOU ? Resultado.ACHOU : Resultado.NADA;
	}

	/**
	 * O som do vasculhar, PROVISÓRIO até a S0 (o contrato do pedido: o som do vasculhar é da S0, pelo material do bloco): o som de bater do
	 * próprio bloco, mais baixo e mais grave, no bloco-chave.
	 */
	static void tocarSom(ServerLevel level, BlockPos pos, BlockState estado) {
		SoundType som = estado.getSoundType();
		level.playSound(null, pos, som.getHitSound(), SoundSource.BLOCKS, 0.6F, som.getPitch() * 0.8F);
	}

	// ------------------------------------------------------------------------------------------------------------ os grupos

	/** A grade de 3 × 2 (a banca de jornal com o CIMA; a caçamba de entulho): a chave é a parte 1 de baixo. */
	@Nullable
	private static Alvo grade(Level level, BlockPos pos, BlockState estado, Forma forma, Candidato c, Direction clicada) {
		String p = valor(estado, "parte");
		int parte = p == null ? -1 : Integer.parseInt(p);
		if (parte < 0 || parte > 5 || !estado.hasProperty(HorizontalDirectionalBlock.FACING)) {
			return null;
		}
		Direction frente = estado.getValue(HorizontalDirectionalBlock.FACING);
		Direction direita = frente.getClockWise();
		Direction tras = frente.getOpposite();
		boolean temCima = valor(estado, "cima") != null;
		BlockPos origem = pos.relative(direita, -(parte % 3)).relative(tras, -(parte / 3));
		if ("true".equals(valor(estado, "cima"))) {
			origem = origem.below();
		}
		BlockPos chave = origem.relative(direita);
		List<BlockPos> grupo = new ArrayList<>();
		grupo.add(chave);
		for (int h = 0; h <= (temCima ? 1 : 0); h++) {
			for (int fila = 0; fila < 2; fila++) {
				for (int col = 0; col < 3; col++) {
					BlockPos q = origem.relative(direita, col).relative(tras, fila).above(h);
					if (!q.equals(chave)) {
						grupo.add(q);
					}
				}
			}
		}
		return new Alvo(chave, forma, saida(c, estado, clicada), List.copyOf(grupo), estado.getBlock(), c);
	}

	/**
	 * A porta do contêiner (2 × 2: a ponta de cada contêiner, que tem 2 de largura e 2 de altura). Só pela face da porta. O par de cima e de
	 * baixo sai da coluna (os blocos de contêiner abaixo, de 2 em 2, desde o chão da pilha); o par do lado, da fileira de portas da mesma face
	 * (fechadas ou abertas, a mesma FACING), de 2 em 2 desde a beira do anti-horário. A chave é a de baixo à esquerda.
	 */
	@Nullable
	private static Alvo portaDoConteiner(Level level, BlockPos pos, BlockState estado, Forma forma, Candidato c, @Nullable Direction face) {
		if (!estado.hasProperty(HorizontalDirectionalBlock.FACING)) {
			return null;
		}
		Direction porta = estado.getValue(HorizontalDirectionalBlock.FACING);
		if (face != null && face != porta) {
			return null;
		}
		Block bloco = estado.getBlock();
		int abaixo = 0;
		while (abaixo < 64 && level.getBlockState(pos.below(abaixo + 1)).is(bloco)) {
			abaixo++;
		}
		BlockPos baixo = abaixo % 2 == 0 ? pos.immutable() : pos.below();
		Direction esquerda = porta.getCounterClockWise();
		int aEsquerda = 0;
		while (aEsquerda < 64 && ehPorta(level.getBlockState(pos.relative(esquerda, aEsquerda + 1)), bloco, porta)) {
			aEsquerda++;
		}
		BlockPos chave = aEsquerda % 2 == 0 ? baixo : baixo.relative(esquerda);
		Direction direita = porta.getClockWise();
		List<BlockPos> grupo = List.of(chave, chave.relative(direita), chave.above(), chave.relative(direita).above());
		return new Alvo(chave, forma, porta, grupo, bloco, c);
	}

	/** A porta do contêiner está inteira e fechada: as 4 posições do grupo são a porta FECHADA, viradas para o mesmo lado que a chave. */
	static boolean portaInteira(Level level, Alvo alvo) {
		BlockState daChave = level.getBlockState(alvo.chave());
		if (!daChave.is(alvo.bloco()) || !daChave.hasProperty(HorizontalDirectionalBlock.FACING)) {
			return false;
		}
		Direction porta = daChave.getValue(HorizontalDirectionalBlock.FACING);
		for (BlockPos p : alvo.grupo()) {
			BlockState s = level.getBlockState(p);
			if (!s.is(alvo.bloco()) || s.getValue(HorizontalDirectionalBlock.FACING) != porta || !alvo.forma().guarda(valor(s, alvo.forma().propriedade()))) {
				return false;
			}
		}
		return true;
	}

	/** A ponta da porta (fechada ou aberta) do contêiner, virada para 'porta'. */
	private static boolean ehPorta(BlockState s, Block bloco, Direction porta) {
		if (!s.is(bloco) || s.getValue(HorizontalDirectionalBlock.FACING) != porta) {
			return false;
		}
		String parte = valor(s, "parte");
		return "porta".equals(parte) || "aberta".equals(parte);
	}

	private static boolean mesmaFrente(BlockState a, BlockState b) {
		return !a.hasProperty(HorizontalDirectionalBlock.FACING) || !b.hasProperty(HorizontalDirectionalBlock.FACING)
				|| a.getValue(HorizontalDirectionalBlock.FACING) == b.getValue(HorizontalDirectionalBlock.FACING);
	}

	private static Direction saida(Candidato c, BlockState estado, Direction clicada) {
		return switch (c.saida()) {
			case CLIQUE -> clicada;
			case CIMA -> Direction.UP;
			case FRENTE -> estado.hasProperty(HorizontalDirectionalBlock.FACING) ? estado.getValue(HorizontalDirectionalBlock.FACING) : clicada;
		};
	}

	// ------------------------------------------------------------------------------------------------------------ as propriedades pelo nome

	/** O valor (o nome serializado) da propriedade 'nome' do estado, ou null se o bloco não a tem. */
	@Nullable
	public static String valor(BlockState estado, @Nullable String nome) {
		if (nome == null) {
			return null;
		}
		Property<?> p = estado.getBlock().getStateDefinition().getProperty(nome);
		return p == null ? null : nomeDoValor(estado, p);
	}

	/** O estado com a propriedade 'nome' no valor dado (o mesmo estado, se o bloco não a tem ou o valor não existe). */
	public static BlockState comValor(BlockState estado, @Nullable String nome, String valor) {
		if (nome == null) {
			return estado;
		}
		Property<?> p = estado.getBlock().getStateDefinition().getProperty(nome);
		return p == null ? estado : comValor(estado, p, valor);
	}

	private static <T extends Comparable<T>> String nomeDoValor(BlockState estado, Property<T> p) {
		return p.getName(estado.getValue(p));
	}

	private static <T extends Comparable<T>> BlockState comValor(BlockState estado, Property<T> p, String valor) {
		return p.getValue(valor).map(v -> estado.setValue(p, v)).orElse(estado);
	}
}
