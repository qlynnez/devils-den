package com.devilsden.criaturas.goals.abrigo;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.devilsden.criaturas.DevilsDenCriaturas;
import com.devilsden.criaturas.blocos.BlocosDasLuzes;
import com.devilsden.criaturas.lampiao.BlocoDoLampiao;
import com.devilsden.criaturas.lampiao.Lampiao;
import com.devilsden.criaturas.lampiao.TempoDoLampiao;
import com.devilsden.criaturas.noite.LugarDeNascer;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;

/**
 * AS LUZES QUE APAGAM (a J4 dos ajustes da Alpha, 26/11/2026; o dono, 22/11/2026: "uma lógica em que as tochas apagam na chuva e apagam depois
 * de algum tempo, quando você deixa elas colocadas no chão (porque eu estava jogando aqui e percebi que, se você só colocar uma tocha, a
 * criatura só foge, então não é tão interessante)"). Na família do abrigo, junto da fogueira que já queima lenha ({@link Fogueiras}).
 * <ul>
 * <li><b>o relógio</b> (a D1): só a luz que o JOGADOR põe pelo item (o {@code BlocoPostoMixin}): a tocha e a das almas, no chão e na parede,
 * sorteiam de 3 a 6 min (a faixa da fogueira sem lenha); a lanterna, a das almas e a abóbora acesa, de 10 a 15 min (a D7). O relógio mora
 * num anexo do chunk ({@link #TIPO}, o molde da {@link MarcaDoPosto}); a luz posta por {@code setBlock} (os GameTests, o comando) e a posta
 * antes desta versão não têm relógio: ficam acesas e voltam inteiras;</li>
 * <li><b>o pulso</b> a cada {@link #PULSO} tiques: o tique agendado do jogo ({@code level.scheduleTick}), que o {@code RelogioDaLuzMixin}
 * entrega aqui (o {@code ServerLevel.tickBlock}). O jogo salva o atraso relativo e só roda o tique em chunk que tica: o relógio para com o
 * chunk parado, como a lenha da fogueira;</li>
 * <li><b>a chuva</b> (a D2): a cada pulso, com o {@code level.isRainingAt} (o céu à vista e o bioma com chuva: a Floresta Morta e o Leito
 * Seco), {@link #CHANCE_NA_CHUVA} de apagar a tocha (~5 s na mediana, 95% em ~21 s). A lanterna e a abóbora não apagam na chuva. As
 * tempestades de areia e de poeira não apagam, por ora;</li>
 * <li><b>o aviso</b> (a D5): com o resto na janela de 20 a 40 s, a tocha vira a TOCHA BAIXA (a luz cai de 14 para 10); a lanterna e a
 * abóbora soltam a fumaça e o estalo a cada pulso (PROPOSTA: sem bloco de chama baixa);</li>
 * <li><b>o apagar</b> (a D3): a tocha vira a TOCHA QUEIMADA (no chão ou na parede, com a face), a lanterna vira a LANTERNA APAGADA, a
 * abóbora volta a ser a abóbora entalhada; o chiado da fogueira, a fumaça e o aviso {@code TOCHA_APAGOU};</li>
 * <li><b>a arrancada</b> (a D4): a acesa arrancada não volta inteira (a tabela de loot com a {@link LuzInteira}): só nos primeiros
 * {@link #PERDAO} tiques depois de posta (o clique errado) e na luz sem relógio. O relógio da luz que saiu (o jogador a quebrou, a água,
 * o pistão, o apoio que caiu) sai no PRÓXIMO PULSO, quando o tique agendado cai no lugar sem a luz: o {@code PlayerBlockBreakEvents.AFTER}
 * da Fabric dispara no {@code Block.destroy}, ANTES do loot (o {@code playerDestroy}), e tirar ali apagava o relógio que a condição lê (o
 * GameTest do graveto pegou, 27/11/2026);</li>
 * <li><b>o pilar que afunda</b> leva o relógio junto ({@link #mover}, no {@code RoerOAbrigo}).</li>
 * </ul>
 * Ela nunca apaga nada (a Q12): quem apaga é o tempo e a chuva. Os números são PROPOSTA (o padrão do integrador, 26/11/2026).
 * <p>
 * Desde o Topo do Nether, etapa 3 (02/12/2026), o LAMPIÃO ({@link Lampiao}) é mais um tipo: o relógio vem do item (o
 * {@code BlocoDoLampiao.setPlacedBy}, não o sorteio do {@link #aoPor}), a chama baixa é a propriedade {@code baixa} do próprio bloco (a luz
 * 15 cai para 11, na janela de 60 a 120 s), a chuva não o apaga, o apagar vira o {@code lampiao_apagado} com o som da vela, e o tempo volta
 * ao item no loot (a função {@code tempo_do_lampiao}).
 */
public final class LuzesQueApagam {
	/** O anexo do chunk: devilsden_criaturas:relogios. Registrado no onInitialize (antes do 1º chunk lido do disco). */
	public static final AttachmentType<RelogiosDoChunk> TIPO = AttachmentRegistry.createPersistent(DevilsDenCriaturas.id("relogios"),
			RelogiosDoChunk.CODEC);

	public static final int SEGUNDO = 20;
	public static final int MINUTO = 60 * SEGUNDO;
	/** O pulso: a cada 2 s o relógio desconta, a chuva sorteia e o tique se agenda de novo. */
	public static final int PULSO = 2 * SEGUNDO;
	/** A tocha posta: de 3 a 6 min (a fogueira sem lenha, {@link Fogueiras#ACESA_MIN} e {@link Fogueiras#ACESA_MAX}). */
	public static final int TOCHA_MIN = 3 * MINUTO;
	public static final int TOCHA_MAX = 6 * MINUTO;
	/** A lanterna e a abóbora acesa: de 10 a 15 min (a D7). */
	public static final int LANTERNA_MIN = 10 * MINUTO;
	public static final int LANTERNA_MAX = 15 * MINUTO;
	/** A janela do aviso (a chama baixa da tocha; a fumaça e o estalo da lanterna e da abóbora): os últimos 20 a 40 s. */
	public static final int AVISO_MIN = 20 * SEGUNDO;
	public static final int AVISO_MAX = 40 * SEGUNDO;
	/** A chance de a chuva apagar a tocha exposta em cada pulso (o molde do fogo do jogo, {@code FireBlock.java:155-156}). */
	public static final float CHANCE_NA_CHUVA = 0.25F;
	/** O perdão do clique errado: nos primeiros 3 s depois de posta, a luz arrancada volta inteira. */
	public static final int PERDAO = 3 * SEGUNDO;

	/** O que cada luz é. */
	public enum Tipo {
		/** a tocha e a das almas, acesas (no chão e na parede) */
		TOCHA(true),
		/** a chama baixa (as 4 dos {@link BlocosDasLuzes}) */
		TOCHA_BAIXA(true),
		/** a lanterna e a das almas (no chão e penduradas) */
		LANTERNA(false),
		/** a abóbora acesa */
		ABOBORA(false),
		/** o lampião aceso (a chama inteira ou baixa; o Topo do Nether, etapa 3): a vela atrás do vidro, a chuva não o apaga */
		LAMPIAO(false);

		/** A chuva a apaga (a chama exposta); a da lanterna e a da abóbora ficam dentro. */
		public final boolean apagaNaChuva;

		Tipo(boolean apagaNaChuva) {
			this.apagaNaChuva = apagaNaChuva;
		}
	}

	private static boolean iniciada;

	private LuzesQueApagam() {
	}

	/**
	 * Os blocos novos, a condição do loot e o zerar da medida do fogo quando o servidor para (o mundo que fecha). Chamado pelo
	 * {@code MetasDoAbrigo.iniciar()} (o onInitialize).
	 */
	public static void iniciar() {
		if (iniciada) {
			return;
		}
		iniciada = true;
		BlocosDasLuzes.registrar();
		Lampiao.registrar();
		Registry.register(BuiltInRegistries.LOOT_CONDITION_TYPE, LuzInteira.ID, LuzInteira.TIPO);
		ServerLifecycleEvents.SERVER_STOPPED.register(servidor -> LugarDeNascer.zerarMedida());
	}

	/** O tipo da luz que queima, ou null (as outras luzes e todo o resto: a tocha de redstone, a vela, a fogueira, que já tem lenha). */
	@Nullable
	public static Tipo tipo(Block b) {
		if (b == Blocks.TORCH || b == Blocks.WALL_TORCH || b == Blocks.SOUL_TORCH || b == Blocks.SOUL_WALL_TORCH) {
			return Tipo.TOCHA;
		}
		if (b == Blocks.LANTERN || b == Blocks.SOUL_LANTERN) {
			return Tipo.LANTERNA;
		}
		if (b == Blocks.JACK_O_LANTERN) {
			return Tipo.ABOBORA;
		}
		if (Lampiao.aceso(b)) {
			return Tipo.LAMPIAO;
		}
		return BlocosDasLuzes.baixa(b) ? Tipo.TOCHA_BAIXA : null;
	}

	/** A chama acesa que conta como FOGO na encenação (a D8 (1) da Q50 b): a tocha (acesa ou baixa), a lanterna e o lampião; a abóbora não. */
	public static boolean chamaAcesa(Block b) {
		Tipo t = tipo(b);
		return t == Tipo.TOCHA || t == Tipo.TOCHA_BAIXA || t == Tipo.LANTERNA || t == Tipo.LAMPIAO;
	}

	/** A duração sorteada de uma luz nova (a tocha de 3 a 6 min; a lanterna e a abóbora de 10 a 15; o lampião cheio, fixo). */
	public static int duracao(Tipo t, RandomSource r) {
		if (t == Tipo.LAMPIAO) {
			return Lampiao.DURACAO;
		}
		return t == Tipo.TOCHA || t == Tipo.TOCHA_BAIXA ? sortear(r, TOCHA_MIN, TOCHA_MAX) : sortear(r, LANTERNA_MIN, LANTERNA_MAX);
	}

	/** A janela do aviso sorteada (de 20 a 40 s). */
	public static int janela(RandomSource r) {
		return sortear(r, AVISO_MIN, AVISO_MAX);
	}

	static int sortear(RandomSource r, int min, int max) {
		return min + r.nextInt(max - min + 1);
	}

	// ---------------------------------------------------------------- o relógio no anexo

	/** O relógio da luz em {@code pos} (só no servidor, só no chunk carregado), ou null. */
	@Nullable
	public static RelogiosDoChunk.Relogio relogio(Level level, BlockPos pos) {
		LevelChunk chunk = MarcaDoPosto.chunk(level, pos);
		RelogiosDoChunk m = chunk == null ? null : chunk.getAttached(TIPO);
		return m == null ? null : m.de(pos.asLong());
	}

	/** O jogador pôs {@code estado} em {@code pos} (o mixin do BlockItem): a luz que queima ganha o relógio e o 1º pulso. */
	public static void aoPor(Level level, @Nullable Player jogador, BlockPos pos, BlockState estado) {
		if (jogador == null || !(level instanceof ServerLevel servidor)) {
			return;
		}
		Tipo t = tipo(estado.getBlock());
		// o lampião ganha o relógio do item (o BlocoDoLampiao.setPlacedBy): uma só fonte, sem o sorteio
		if (t == null || t == Tipo.TOCHA_BAIXA || t == Tipo.LAMPIAO) {
			return;
		}
		darRelogio(servidor, pos, estado, duracao(t, servidor.random));
	}

	/**
	 * Dá à luz em {@code pos} o relógio com {@code resto} tiques, a janela sorteada e a hora de agora, e agenda o 1º pulso (o pôr do jogador;
	 * o {@code /dd criatura abrigo tocha relogio}). Devolve se deu (a luz que queima, no chunk carregado).
	 */
	public static boolean darRelogio(ServerLevel level, BlockPos lugar, BlockState estado, int resto) {
		return darRelogio(level, lugar, estado, resto, Lampiao.aceso(estado.getBlock()) ? TempoDoLampiao.janela(level.random) : janela(level.random));
	}

	/** O mesmo, com a janela do aviso dada (o lampião: de 60 a 120 s). */
	public static boolean darRelogio(ServerLevel level, BlockPos lugar, BlockState estado, int resto, int janela) {
		// o tique agendado guarda a posição: a mutável do betweenClosed (o /dd) mudaria depois
		BlockPos pos = lugar.immutable();
		LevelChunk chunk = MarcaDoPosto.chunk(level, pos);
		if (chunk == null || tipo(estado.getBlock()) == null) {
			return false;
		}
		RelogiosDoChunk m = chunk.getAttached(TIPO);
		if (m == null) {
			m = new RelogiosDoChunk();
		}
		m.por(pos.asLong(), Math.max(1, resto), janela, level.getGameTime());
		salvar(chunk, m);
		level.scheduleTick(pos, estado.getBlock(), PULSO);
		return true;
	}

	/** Põe o resto do relógio em {@code pos} (o /dd e os GameTests); devolve se havia relógio. */
	public static boolean definirResto(Level level, BlockPos pos, int resto) {
		LevelChunk chunk = MarcaDoPosto.chunk(level, pos);
		RelogiosDoChunk m = chunk == null ? null : chunk.getAttached(TIPO);
		RelogiosDoChunk.Relogio r = m == null ? null : m.de(pos.asLong());
		if (r == null) {
			return false;
		}
		r.resto = Math.max(1, resto);
		chunk.setUnsaved(true);
		return true;
	}

	/** Tira o relógio da posição (a luz apagou; a luz saiu, no pulso que cai no lugar sem ela). */
	public static void tirar(Level level, BlockPos pos) {
		LevelChunk chunk = MarcaDoPosto.chunk(level, pos);
		RelogiosDoChunk m = chunk == null ? null : chunk.getAttached(TIPO);
		if (m != null && m.tirar(pos.asLong()) != null) {
			salvar(chunk, m);
		}
	}

	/**
	 * O relógio muda de lugar com a luz (o pilar que afunda, o {@code RoerOAbrigo}: a luz presa desce uma altura, e a abóbora acesa posta na
	 * coluna desce com ela), e o pulso se agenda no lugar novo. Sem relógio em {@code de}, nada.
	 */
	public static void mover(Level level, BlockPos de, BlockPos para, BlockState estado) {
		if (!(level instanceof ServerLevel servidor) || de.equals(para)) {
			return;
		}
		// o relógio só muda de lugar junto com uma luz que queima: o que ficou num lugar sem ela (o bloco posto ali nos 2 s antes do pulso que o
		// tiraria) sai aqui, senão ficaria órfão para sempre (sem tique no lugar novo; a revisão da J4)
		if (tipo(estado.getBlock()) == null) {
			tirar(level, de);
			return;
		}
		LevelChunk cDe = MarcaDoPosto.chunk(level, de);
		LevelChunk cPara = MarcaDoPosto.chunk(level, para);
		RelogiosDoChunk mDe = cDe == null ? null : cDe.getAttached(TIPO);
		if (mDe == null || cPara == null) {
			return;
		}
		RelogiosDoChunk.Relogio r = mDe.tirar(de.asLong());
		if (r == null) {
			return;
		}
		salvar(cDe, mDe);
		RelogiosDoChunk mPara = cPara.getAttached(TIPO);
		if (mPara == null) {
			mPara = new RelogiosDoChunk();
		}
		mPara.por(para.asLong(), r.resto, r.baixa, r.postaEm);
		salvar(cPara, mPara);
		servidor.scheduleTick(para.immutable(), estado.getBlock(), PULSO);
	}

	/** A luz arrancada volta inteira? Sem relógio (a de antes, a do setBlock), sim; com ele, só nos primeiros {@link #PERDAO} tiques. */
	public static boolean inteira(@Nullable Level level, BlockPos pos) {
		if (level == null) {
			return true;
		}
		RelogiosDoChunk.Relogio r = relogio(level, pos);
		return r == null || level.getGameTime() - r.postaEm < PERDAO;
	}

	/** As luzes com relógio a ≤ {@code raio} blocos (o /dd), com o estado delas. */
	public static List<BlockPos> comRelogioPerto(ServerLevel level, BlockPos centro, int raio) {
		List<BlockPos> achadas = new ArrayList<>();
		for (int cx = (centro.getX() - raio) >> 4; cx <= (centro.getX() + raio) >> 4; cx++) {
			for (int cz = (centro.getZ() - raio) >> 4; cz <= (centro.getZ() + raio) >> 4; cz++) {
				LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
				RelogiosDoChunk m = chunk == null ? null : chunk.getAttached(TIPO);
				if (m == null) {
					continue;
				}
				for (long p : m.posicoes()) {
					BlockPos q = BlockPos.of(p);
					if (q.closerThan(centro, raio + 0.5)) {
						achadas.add(q);
					}
				}
			}
		}
		achadas.sort((a, b) -> Double.compare(a.distSqr(centro), b.distSqr(centro)));
		return achadas;
	}

	private static void salvar(LevelChunk chunk, RelogiosDoChunk m) {
		chunk.setAttached(TIPO, m.vazio() ? null : m);
		chunk.setUnsaved(true);
	}

	// ---------------------------------------------------------------- o pulso

	/**
	 * O tique agendado de um bloco que queima (o {@code RelogioDaLuzMixin}, na cabeça do {@code ServerLevel.tickBlock}): o pulso, se o bloco
	 * ainda está lá; se a luz saiu sem o jogador (a água, a explosão, o apoio que caiu), o relógio sai.
	 */
	public static void pulsoAgendado(ServerLevel level, BlockPos pos, Block bloco) {
		BlockState estado = level.getBlockState(pos);
		if (!estado.is(bloco)) {
			if (tipo(estado.getBlock()) == null) {
				tirar(level, pos);
			}
			return;
		}
		pulso(level, pos, estado);
	}

	/** Um pulso: a chuva, o desconto, o aviso e o próximo tique; no fim, apaga. Sem relógio (a luz de antes, a do setBlock), nada. */
	static void pulso(ServerLevel level, BlockPos pos, BlockState estado) {
		LevelChunk chunk = MarcaDoPosto.chunk(level, pos);
		RelogiosDoChunk m = chunk == null ? null : chunk.getAttached(TIPO);
		RelogiosDoChunk.Relogio r = m == null ? null : m.de(pos.asLong());
		if (r == null) {
			return;
		}
		Tipo t = tipo(estado.getBlock());
		if (t == null) {
			tirar(level, pos);
			return;
		}
		// o perdão de 3 s vale também na chuva: a tocha posta no lugar errado volta inteira (a D4; a revisão da J4)
		boolean noPerdao = level.getGameTime() - r.postaEm < PERDAO;
		if (t.apagaNaChuva && !noPerdao && level.isRainingAt(pos) && level.random.nextFloat() < CHANCE_NA_CHUVA) {
			apagar(level, pos, estado, r, "pela chuva");
			return;
		}
		r.resto -= PULSO;
		if (r.resto <= 0) {
			apagar(level, pos, estado, r, "pelo tempo");
			return;
		}
		chunk.setUnsaved(true);
		Block proximo = estado.getBlock();
		if (r.resto <= r.baixa) {
			if (t == Tipo.TOCHA) {
				BlockState baixa = baixa(estado);
				trocar(level, pos, estado, baixa);
				fumaca(level, pos, baixa, 4);
				proximo = baixa.getBlock();
				AvisosDoAbrigo.avisar(null, AvisosDoAbrigo.Tipo.CHAMA_BAIXOU, pos, r.resto, nome(estado) + ", a chama baixa");
			} else if (t == Tipo.LAMPIAO && !estado.getValue(BlocoDoLampiao.BAIXA)) {
				// o lampião: a chama baixa no próprio bloco (a luz 15 cai para 11), o mesmo bloco no próximo tique
				BlockState baixa = estado.setValue(BlocoDoLampiao.BAIXA, true);
				trocar(level, pos, estado, baixa);
				fumaca(level, pos, baixa, 4);
				AvisosDoAbrigo.avisar(null, AvisosDoAbrigo.Tipo.CHAMA_BAIXOU, pos, r.resto, nome(estado) + ", a chama baixa");
			} else if (t == Tipo.LANTERNA || t == Tipo.ABOBORA || t == Tipo.LAMPIAO) {
				fumaca(level, pos, estado, 3);
				level.playSound(null, pos, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 0.6F, 0.8F + level.random.nextFloat() * 0.3F);
			}
		}
		level.scheduleTick(pos, proximo, PULSO);
	}

	/** Apaga: o bloco do que sobra, o chiado da fogueira, a fumaça e o aviso (com a idade da luz e a causa). */
	static void apagar(ServerLevel level, BlockPos pos, BlockState estado, RelogiosDoChunk.Relogio r, String causa) {
		tirar(level, pos);
		trocar(level, pos, estado, apagada(estado));
		if (Lampiao.aceso(estado.getBlock())) {
			// a vela do dono: o som da vela que se apaga
			level.playSound(null, pos, SoundEvents.CANDLE_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 1.0F);
		} else {
			SonsDoAbrigo.tocador().apagar(level, pos);
		}
		fumaca(level, pos, estado, 10);
		long idade = Math.max(0L, level.getGameTime() - r.postaEm);
		AvisosDoAbrigo.avisar(null, AvisosDoAbrigo.Tipo.TOCHA_APAGOU, pos, (int) Math.min(Integer.MAX_VALUE, idade), nome(estado) + ", " + causa);
	}

	/** Troca a luz pelo bloco novo; a marca do posto passa a ele (a luz posta continua posta). */
	public static void trocar(ServerLevel level, BlockPos pos, BlockState de, BlockState para) {
		boolean posta = MarcaDoPosto.posto(level, pos, de);
		level.setBlock(pos, para, Block.UPDATE_ALL);
		if (posta) {
			MarcaDoPosto.marcar(level, pos, para.getBlock());
		}
	}

	/** A chama baixa da tocha acesa, com a face (a das almas, a das almas). */
	public static BlockState baixa(BlockState s) {
		Block b = s.getBlock();
		if (b == Blocks.WALL_TORCH) {
			return BlocosDasLuzes.TOCHA_BAIXA_PAREDE.defaultBlockState().setValue(WallTorchBlock.FACING, s.getValue(WallTorchBlock.FACING));
		}
		if (b == Blocks.SOUL_WALL_TORCH) {
			return BlocosDasLuzes.TOCHA_BAIXA_ALMAS_PAREDE.defaultBlockState().setValue(WallTorchBlock.FACING, s.getValue(WallTorchBlock.FACING));
		}
		return (b == Blocks.SOUL_TORCH ? BlocosDasLuzes.TOCHA_BAIXA_ALMAS : BlocosDasLuzes.TOCHA_BAIXA).defaultBlockState();
	}

	/** O que sobra da luz apagada, com a face: a tocha queimada, a lanterna apagada, a abóbora entalhada. */
	public static BlockState apagada(BlockState s) {
		Block b = s.getBlock();
		if (b instanceof WallTorchBlock) {
			return BlocosDasLuzes.TOCHA_QUEIMADA_PAREDE.defaultBlockState().setValue(WallTorchBlock.FACING, s.getValue(WallTorchBlock.FACING));
		}
		if (b == Blocks.LANTERN || b == Blocks.SOUL_LANTERN) {
			return BlocosDasLuzes.LANTERNA_APAGADA.defaultBlockState().setValue(LanternBlock.HANGING, s.getValue(LanternBlock.HANGING)).setValue(
					LanternBlock.WATERLOGGED, s.getValue(LanternBlock.WATERLOGGED));
		}
		if (Lampiao.aceso(b)) {
			return Lampiao.apagadoComo(s);
		}
		if (b == Blocks.JACK_O_LANTERN) {
			return Blocks.CARVED_PUMPKIN.defaultBlockState().setValue(CarvedPumpkinBlock.FACING, s.getValue(CarvedPumpkinBlock.FACING));
		}
		return BlocosDasLuzes.TOCHA_QUEIMADA.defaultBlockState();
	}

	/** O nome da luz no aviso. */
	static String nome(BlockState s) {
		Block b = s.getBlock();
		if (b == Blocks.SOUL_TORCH || b == Blocks.SOUL_WALL_TORCH || b == BlocosDasLuzes.TOCHA_BAIXA_ALMAS || b == BlocosDasLuzes.TOCHA_BAIXA_ALMAS_PAREDE) {
			return "a tocha das almas";
		}
		Tipo t = tipo(b);
		if (t == Tipo.LAMPIAO) {
			return "o lampião";
		}
		if (t == Tipo.LANTERNA) {
			return b == Blocks.SOUL_LANTERN ? "a lanterna das almas" : "a lanterna";
		}
		return t == Tipo.ABOBORA ? "a abóbora acesa" : "a tocha";
	}

	/** A fumaça da ponta da chama (o servidor manda aos clientes perto). */
	static void fumaca(ServerLevel level, BlockPos pos, BlockState s, int quantas) {
		Vec3 p = ponta(pos, s);
		level.sendParticles(ParticleTypes.SMOKE, p.x, p.y, p.z, quantas, 0.06, 0.08, 0.06, 0.01);
	}

	/** Onde fica a chama: a ponta da tocha (a da parede, inclinada), o meio da lanterna, o alto da abóbora. */
	static Vec3 ponta(BlockPos pos, BlockState s) {
		Block b = s.getBlock();
		if (b instanceof WallTorchBlock) {
			Direction fora = s.getValue(WallTorchBlock.FACING).getOpposite();
			return new Vec3(pos.getX() + 0.5 + 0.27 * fora.getStepX(), pos.getY() + 0.9, pos.getZ() + 0.5 + 0.27 * fora.getStepZ());
		}
		Tipo t = tipo(b);
		if (t == Tipo.LAMPIAO) {
			return Lampiao.ponta(pos, s);
		}
		if (t == Tipo.LANTERNA) {
			return new Vec3(pos.getX() + 0.5, pos.getY() + (s.getValue(LanternBlock.HANGING) ? 0.5 : 0.4), pos.getZ() + 0.5);
		}
		if (t == Tipo.ABOBORA) {
			return new Vec3(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5);
		}
		return new Vec3(pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5);
	}
}
