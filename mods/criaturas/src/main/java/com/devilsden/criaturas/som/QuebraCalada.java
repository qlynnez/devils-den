package com.devilsden.criaturas.som;

import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * A QUEBRA CALADA DA SILENCIOSA (a 3ª onda da revisão independente, 21/11/2026: o FALTA do acréscimo da porta, o D15; o pacote da V6).
 * <p>
 * O bloco que ela rói quebra com o evento 2001 do jogo (as partículas e o som), que vai a quem está a até 64 blocos e soa a 16. Dela, o
 * evento vai pelo pacote direto só a quem está a menos de 8 blocos (a regra da V6, {@link VozDaCriatura#ouveNoMundo}), e quem está de 8 a 64
 * vê as partículas do bloco, sem o som ({@link #blocoQueQuebra}).
 * <p>
 * O QUE QUEBRA POR TABELA: tirado o bloco (o {@code removeBlock} com os vizinhos), o jogo quebra no mesmo tique quem perdeu o apoio (o
 * {@code Block.updateOrDestroy} → o {@code Level.destroyBlock} → o 2001: a outra metade da porta de ferro, a escada, a placa de parede, o
 * botão e a alavanca presos nele; a planta comum em cima dele, a flor, a grama, a muda e a plantação, pelo {@code BushBlock.updateShape},
 * que dá o ar); e a moldura, o quadro e o nó da guia caem no tique deles, com o som deles a 16 blocos ({@code HangingEntity.tick}: a cada
 * 100 tiques). Com o {@link #tirar}, a ação de tirar roda numa ZONA: todo 2001 que o servidor manda dentro dela (o mixin do
 * {@code ServerLevel.levelEvent}, {@link #desviar}) vira o {@link #blocoQueQuebra}; e, no fim, o pendurado que ficou sem apoio na área cai
 * na hora, sem o som do jogo, e o som dele, nas mesmas condições do jogo (o quadro só com o {@code doEntityDrops} ligado; nenhum, se ele já
 * era calado), vai só a quem está a menos de 8 blocos. O bloco quebra igual, os itens caem igual: só o som muda.
 * <p>
 * O PILAR QUE AFUNDA (a 4ª onda da revisão, 21/11/2026): a base tirada roda na zona SEM a procura dos pendurados (a área nula), porque a
 * coluna desce logo depois para o lugar dela, no mesmo tique, e o pendurado preso na base fica preso no bloco que desceu, como no jogo
 * (ele só confere o apoio no tique dele, e a base já está cheia). A procura fica para a zona do afundar, depois que a coluna desceu: cai
 * só o que continuou sem apoio (a moldura no lado do topo).
 * <p>
 * Só no fio do servidor (a zona é dele). Fica de fora o que quebra num tique depois, pelo tique agendado: a cana-de-açúcar, o cacto, o
 * bambu já crescido, as trepadeiras-choronas, as retorcidas e as das cavernas, a alga (e o talo de alga), a planta e a flor do coro, o
 * caule da plantaforma grande, o andaime, o espeleotema pontiagudo em pé e o bloco que cai (a 5ª e a 6ª onda da revisão, 21/11/2026: o
 * {@code updateShape} deles agenda o tique, e no tique vem o {@code destroyBlock}; no bloco que cai, o {@code FallingBlockEntity.fall}: ele
 * vira a entidade que cai, e o som, quando há, é o do pouso; tudo já fora da zona); e o que se apoia neles quebra junto, no tique deles,
 * também fora da zona (por exemplo, a folha da plantaforma grande em cima do caule; a tocha, a placa, o botão, a alavanca ou a escada
 * presos no bloco que cai, que estouram com o som do jogo). A muda de bambu e a trepadeira comum quebram na hora e já saem caladas. No
 * abrigo, raro.
 */
public final class QuebraCalada {
	/** Até onde o jogo manda o evento do bloco que quebra ({@code ServerLevel.levelEvent}: 64 blocos). */
	public static final double EVENTO_ATE = 64.0;

	/** A zona: quantas ações caladas estão rodando agora, e em que fio (o do servidor). */
	private static int dentro;
	@Nullable
	private static Thread fio;

	private QuebraCalada() {
	}

	/**
	 * Roda a ação de tirar o bloco (o {@code removeBlock}, o pilar que afunda); se {@code calada} (a silenciosa), dentro da zona, e depois
	 * derruba sem o som do jogo os pendurados sem apoio na {@code area} (nula: sem a procura, a base do pilar que vai afundar). Devolve o que
	 * a ação devolve.
	 */
	public static <T> T tirar(boolean calada, ServerLevel level, @Nullable AABB area, Supplier<T> acao) {
		if (!calada) {
			return acao.get();
		}
		Thread antes = fio;
		fio = Thread.currentThread();
		dentro++;
		T r;
		try {
			r = acao.get();
		} finally {
			dentro--;
			fio = dentro > 0 ? antes : null;
		}
		if (area != null) {
			penduradosSemApoio(level, area);
		}
		return r;
	}

	/** A zona está aberta neste fio? */
	public static boolean naZona() {
		return dentro > 0 && Thread.currentThread() == fio;
	}

	/**
	 * (o mixin, na cabeça do {@code ServerLevel.levelEvent}) Dentro da zona, o bloco que quebra por tabela (o 2001) vai pelo
	 * {@link #blocoQueQuebra}; devolve verdadeiro, e o do jogo não sai. Fora dela, ou outro evento, falso: o jogo segue.
	 */
	public static boolean desviar(ServerLevel level, int tipo, BlockPos pos, int dado) {
		if (tipo != LevelEvent.PARTICLES_DESTROY_BLOCK || !naZona()) {
			return false;
		}
		blocoQueQuebra(level, pos, Block.stateById(dado));
		return true;
	}

	/**
	 * O bloco que quebra, da silenciosa: o evento 2001 só a quem está a menos de 8 blocos; a quem está de 8 a 64, as partículas do bloco, sem
	 * o som. O limite das partículas DESLIGADO (o D15): o {@code sendParticles} com ele ligado só manda a quem está a até 32 blocos
	 * ({@code ServerLevel.java:1141}) e o cliente corta a 32; o 2001 do jogo chegava a 64.
	 */
	public static void blocoQueQuebra(ServerLevel level, BlockPos pos, BlockState estado) {
		SonsDaCriatura.eventoNoMundo(level, LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(estado), true);
		Vec3 m = Vec3.atCenterOf(pos);
		BlockParticleOption particula = new BlockParticleOption(ParticleTypes.BLOCK, estado);
		for (ServerPlayer j : level.players()) {
			double d = Math.sqrt(j.distanceToSqr(m));
			if (!VozDaCriatura.ouveNoMundo(true, d) && d <= EVENTO_ATE) {
				level.sendParticles(j, particula, true, m.x, m.y, m.z, 24, 0.25, 0.25, 0.25, 0.05);
			}
		}
	}

	/**
	 * Os pendurados (a moldura, o quadro, o nó da guia) na área que perderam o apoio caem agora, como no tique deles (o {@code discard} e o
	 * {@code dropItem}: o item cai igual), sem o som do jogo (o {@code setSilent}: o {@code Entity.playSound} não toca), e o som deles vai só
	 * a quem está a menos de 8 blocos, na categoria e no lugar deles, nas mesmas condições do jogo: o pendurado que já era calado (o
	 * {@code Silent}) cai mudo, e o quadro só soa com o {@code doEntityDrops} ligado ({@link #somDeCair}).
	 */
	static void penduradosSemApoio(ServerLevel level, AABB area) {
		for (HangingEntity h : level.getEntitiesOfClass(HangingEntity.class, area, x -> x.isAlive() && !x.survives())) {
			// o Silent de antes (o /summon e o /data): no jogo, ele cai mudo (o Entity.playSound olha o isSilent)
			SoundEvent som = h.isSilent() ? null : somDeCair(h);
			h.setSilent(true);
			h.discard();
			h.dropItem(null);
			SonsDaCriatura.tocarNoMundo(level, h.position(), som, h.getSoundSource(), 1.0F, 1.0F, true);
		}
	}

	/**
	 * O som do pendurado que cai ({@code ItemFrame.dropItem}, {@code Painting.dropItem}, {@code LeashFenceKnotEntity.dropItem}). O quadro só
	 * soa com o {@code doEntityDrops} ligado: no jogo, o som e o item estão dentro do if da regra ({@code Painting.java:149-156}); a moldura e
	 * o nó soam sempre.
	 */
	@Nullable
	static SoundEvent somDeCair(HangingEntity h) {
		if (h instanceof ItemFrame moldura) {
			return moldura.getBreakSound();
		}
		if (h instanceof Painting) {
			return h.level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS) ? SoundEvents.PAINTING_BREAK : null;
		}
		if (h instanceof LeashFenceKnotEntity) {
			return SoundEvents.LEASH_KNOT_BREAK;
		}
		return null;
	}
}
