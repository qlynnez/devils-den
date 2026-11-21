package com.devilsden.criaturas.som;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.goals.abrigo.SonsDoAbrigo;
import com.devilsden.criaturas.goals.abrigo.TempoDeRoer;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Os sons do ABRIGO com os da V6 (a costura de 20/11/2026; o contrato da V4, pacote 2: {@code SonsDoAbrigo.trocar}, sem mexer nas metas).
 * O que é da criatura (o roer, o estalo molhado; o arranhar) sai das tomadas gravadas ({@link SonsDaCriatura#roer},
 * {@link SonsDaCriatura#arranhar}, com o golpe no material do bloco por referência por baixo); o que é do mundo (a batida e o rangido da porta,
 * a terra, o cavar, a fogueira) fica o som do jogo do {@link SonsDoAbrigo#PROVISORIO}, que é dele.
 * <p>
 * <b>A silenciosa</b> (o conserto da revisão independente, 21/11/2026; a regra de todas, a 2ª onda, o N6): o contrato não passa a
 * criatura, então o tocador olha as que podem ter feito o som (as vivas a até {@link #PERTO_DO_SOM} blocos da célula; na terra, as que se
 * enterram agora, a até {@link #LONGE_DA_VOLTA} do destino). Se TODAS são a silenciosa ({@link VozDaCriatura#caladoNoAbrigo}), os sons que
 * passam por este tocador (o roer, o arranhar, a batida e o rangido da porta, a terra antes de ela sair, o cavar) vão só a quem está a menos
 * de 8 blocos ({@link VozDaCriatura#ouveNoMundo}): os mesmos sons do jogo do PROVISORIO, pelo pacote direto. Com uma comum junto, o som sai
 * como sempre (pode ser dela). A fogueira que apaga ou ganha lenha não é dela: fica como está. Não passam por aqui (e ainda chegam a 16
 * blocos): a porta que ela abre (o som do próprio bloco, no {@code setOpen} do RoerOAbrigo) e o bloco roído que quebra (o
 * {@code levelEvent} 2001), que são da V4, pacote 2.
 */
final class TocadorDoAbrigo implements SonsDoAbrigo.Tocador {
	private static final SonsDoAbrigo.Tocador MUNDO = SonsDoAbrigo.PROVISORIO;
	/** A criatura que rói, arranha ou bate está a até tantos blocos da célula. */
	static final double PERTO_DO_SOM = 3.0;
	/** A terra antes de ela sair: a que se enterra agora, a até tantos blocos do destino (o destino fica a 12 a 24 blocos do alvo dela). */
	static final double LONGE_DA_VOLTA = 64.0;

	/** O "é a silenciosa?" das criaturas vivas a até {@code raio} blocos do lugar (só as que se enterram, se pedido), a mais perto primeiro. */
	static List<Boolean> silenciosasPerto(Level level, BlockPos pos, double raio, boolean soEnterrando) {
		Vec3 c = Vec3.atCenterOf(pos);
		List<CriaturaDoVirus> l = new ArrayList<>(level.getEntitiesOfClass(CriaturaDoVirus.class, new AABB(pos).inflate(raio),
				x -> x.isAlive() && x.distanceToSqr(c) <= raio * raio && (!soEnterrando || x.fase() == Fase.ENTERRANDO)));
		l.sort(Comparator.comparingDouble(x -> x.distanceToSqr(c)));
		List<Boolean> s = new ArrayList<>(l.size());
		for (CriaturaDoVirus x : l) {
			s.add(x.silenciosa());
		}
		return s;
	}

	/** O som perto da célula fica calado? Só se todas as criaturas que podem tê-lo feito são a silenciosa. */
	static boolean calada(Level level, BlockPos pos) {
		return VozDaCriatura.caladoNoAbrigo(silenciosasPerto(level, pos, PERTO_DO_SOM, false));
	}

	@Override
	public void roer(Level level, BlockPos pos, BlockState estado) {
		SonsDaCriatura.roer(level, pos, estado, calada(level, pos));
	}

	@Override
	public void arranhar(Level level, BlockPos pos, BlockState estado) {
		SonsDaCriatura.arranhar(level, pos, estado, calada(level, pos));
	}

	@Override
	public void bater(Level level, BlockPos pos, BlockState estado) {
		if (calada(level, pos)) {
			// o mesmo do PROVISORIO (a batida do jogo pela porta), só a quem está perto
			SonsDaCriatura.eventoNoMundo(level, TempoDeRoer.portaDeMadeira(estado) ? LevelEvent.SOUND_ZOMBIE_WOODEN_DOOR
					: LevelEvent.SOUND_ZOMBIE_IRON_DOOR, pos, 0, true);
		} else {
			MUNDO.bater(level, pos, estado);
		}
	}

	@Override
	public void rangido(Level level, BlockPos pos) {
		if (calada(level, pos)) {
			SonsDaCriatura.tocarNoMundo(level, pos, SoundEvents.WOODEN_DOOR_OPEN, 1.0F, 0.5F, true);
		} else {
			MUNDO.rangido(level, pos);
		}
	}

	@Override
	public void terra(Level level, BlockPos pos) {
		if (VozDaCriatura.caladoNoAbrigo(silenciosasPerto(level, pos, LONGE_DA_VOLTA, true))) {
			SonsDaCriatura.tocarNoMundo(level, pos, SoundEvents.ROOTED_DIRT_BREAK, 1.0F, 0.6F, true);
			SonsDaCriatura.tocarNoMundo(level, pos, SoundEvents.GRAVEL_BREAK, 0.8F, 0.5F, true);
		} else {
			MUNDO.terra(level, pos);
		}
	}

	@Override
	public void cavar(Level level, BlockPos pos) {
		if (calada(level, pos)) {
			SonsDaCriatura.tocarNoMundo(level, pos, SoundEvents.ROOTED_DIRT_BREAK, 1.0F, 0.5F, true);
		} else {
			MUNDO.cavar(level, pos);
		}
	}

	@Override
	public void apagar(Level level, BlockPos pos) {
		MUNDO.apagar(level, pos);
	}

	@Override
	public void lenha(Level level, BlockPos pos) {
		MUNDO.lenha(level, pos);
	}
}
