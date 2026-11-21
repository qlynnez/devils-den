package com.devilsden.criaturas.som;

import org.jetbrains.annotations.Nullable;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.goals.abrigo.SonsDoAbrigo;
import com.devilsden.criaturas.goals.abrigo.TempoDeRoer;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Os sons do ABRIGO com os da V6 (a costura de 20/11/2026; o contrato da V4, pacote 2: {@code SonsDoAbrigo.trocar}, sem mexer nas metas).
 * O que é da criatura (o roer, o estalo molhado; o arranhar) sai das tomadas gravadas ({@link SonsDaCriatura#roer},
 * {@link SonsDaCriatura#arranhar}, com o golpe no material do bloco por referência por baixo); o que é do mundo (a batida e o rangido da porta,
 * a terra, o cavar, a fogueira) fica o som do jogo do {@link SonsDoAbrigo#PROVISORIO}, que é dele.
 * <p>
 * <b>A silenciosa</b> (a revisão independente, 21/11/2026; desde a 3ª onda, o D5 e o D6, a decisão EXATA): o contrato passa a criatura que
 * faz o som ({@code quem}: o {@code RoerOAbrigo} e o {@code PonteDaEntidade} passam a deles), e o tocador decide por ela ({@link #calada}),
 * sem a geometria de antes (a esfera de 3 blocos da célula deixava de fora a silenciosa na borda da brecha de cima, a 3,04 a 3,27 blocos; a
 * regra de todas a até 64 blocos do destino calava a terra dela só sem uma comum se enterrando perto). Da silenciosa, os sons que passam
 * por aqui (o roer, o arranhar, a batida e o rangido da porta, a terra antes de ela sair, o cavar) vão só a quem está a menos de 8 blocos
 * ({@link VozDaCriatura#ouveNoMundo}): os mesmos sons do jogo do PROVISORIO, pelo pacote direto. Os da comum saem como sempre, mesmo com a
 * silenciosa ao lado. A fogueira que apaga ou ganha lenha não é dela: fica como está.
 * <p>
 * O resto do que ela faz soar no abrigo, fora deste tocador, segue a mesma regra no {@code RoerOAbrigo} (a V4, pacote 2, o 265846a6; com a
 * V6 desde a 3ª onda): a porta que ela abre (o som da porta, na categoria dos blocos) e o bloco que ela rói (o 2001) só a menos de 8 blocos,
 * com as partículas a quem está de 8 a 64; e o que quebra por tabela com o bloco dela (a outra metade da porta, a escada, a placa, o botão,
 * a alavanca, a moldura e o quadro), pela {@link QuebraCalada}.
 */
final class TocadorDoAbrigo implements SonsDoAbrigo.Tocador {
	private static final SonsDoAbrigo.Tocador MUNDO = SonsDoAbrigo.PROVISORIO;

	/** O som fica calado (só a menos de 8 blocos)? Só o da silenciosa: quem faz o som decide. */
	static boolean calada(@Nullable CriaturaDoVirus quem) {
		return quem != null && quem.silenciosa();
	}

	@Override
	public void roer(Level level, BlockPos pos, BlockState estado, @Nullable CriaturaDoVirus quem) {
		SonsDaCriatura.roer(level, pos, estado, calada(quem));
	}

	@Override
	public void arranhar(Level level, BlockPos pos, BlockState estado, @Nullable CriaturaDoVirus quem) {
		SonsDaCriatura.arranhar(level, pos, estado, calada(quem));
	}

	@Override
	public void bater(Level level, BlockPos pos, BlockState estado, @Nullable CriaturaDoVirus quem) {
		if (calada(quem)) {
			// o mesmo do PROVISORIO (a batida do jogo pela porta), só a quem está perto
			SonsDaCriatura.eventoNoMundo(level, TempoDeRoer.portaDeMadeira(estado) ? LevelEvent.SOUND_ZOMBIE_WOODEN_DOOR
					: LevelEvent.SOUND_ZOMBIE_IRON_DOOR, pos, 0, true);
		} else {
			MUNDO.bater(level, pos, estado, quem);
		}
	}

	@Override
	public void rangido(Level level, BlockPos pos, @Nullable CriaturaDoVirus quem) {
		if (calada(quem)) {
			SonsDaCriatura.tocarNoMundo(level, pos, SoundEvents.WOODEN_DOOR_OPEN, 1.0F, 0.5F, true);
		} else {
			MUNDO.rangido(level, pos, quem);
		}
	}

	@Override
	public void terra(Level level, BlockPos pos, @Nullable CriaturaDoVirus quem) {
		if (calada(quem)) {
			SonsDaCriatura.tocarNoMundo(level, pos, SoundEvents.ROOTED_DIRT_BREAK, 1.0F, 0.6F, true);
			SonsDaCriatura.tocarNoMundo(level, pos, SoundEvents.GRAVEL_BREAK, 0.8F, 0.5F, true);
		} else {
			MUNDO.terra(level, pos, quem);
		}
	}

	@Override
	public void cavar(Level level, BlockPos pos, @Nullable CriaturaDoVirus quem) {
		if (calada(quem)) {
			SonsDaCriatura.tocarNoMundo(level, pos, SoundEvents.ROOTED_DIRT_BREAK, 1.0F, 0.5F, true);
		} else {
			MUNDO.cavar(level, pos, quem);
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
